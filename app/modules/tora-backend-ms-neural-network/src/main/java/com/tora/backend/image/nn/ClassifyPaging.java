package com.tora.backend.image.nn;

import amten.ml.NeuralNetwork;
import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.common.helpers.ExecuteWithRetries;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.PaginationProcessingRequest;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.core.ToraRepositoryConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Created by SEGEVM on 2/9/2020.
 */
@Service
public class ClassifyPaging {

    private final ToraRepository toraRepository;
    private final ToraDataManager toraDataManager;
    private final UserProfileHolder userProfileHolder;

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public ClassifyPaging(final ToraRepositoryConfiguration toraRepositoryConfiguration,
                          final ToraDataManager toraDataManager, final UserProfileHolder userProfileHolder) {
        this.toraRepository=toraRepositoryConfiguration.getToraRepository();
        this.toraDataManager=toraDataManager;
        this.userProfileHolder=userProfileHolder;
    }

    //Input: list of first line letters
    //Process: get NN of first page and classify letters
    //Find best match of string in tora manager
    //Return instance of Page (with PageData)
    public void classifyPagination(PaginationProcessingRequest paginationProcessingRequest) throws Exception {
        int psn=paginationProcessingRequest.getPsn();
        Map<String,NeuralNetwork> nnMap=toraRepository.getNeuralNetworks(NeuralNetworkEnum.FIRST_PAGE,0);
        NeuralNetwork nn=nnMap.get(CommonMethods.EMPTY_STRING);


        //Find all options of letter indications
        //Build a tree of all options
        Map<Integer,Queue<ComparableImageData>> indicationsQueueHashMap=new HashMap<>();
        ComparableImageDataNode root=new ComparableImageDataNode(null); //root
        ComparableImageDataNode current=root;
        recursivePopulateTree(root,0,paginationProcessingRequest.getComparableImageDataList());

        //Scan the tree and build a list of lists
        List<List<ComparableImageData>> listList=new ArrayList<>();
        scanAndGetListOfLists(listList,root,null);

        List<int[]> predictedClassesList=new ArrayList<>();
        for (List<ComparableImageData> comparableImageDataList : listList) {
            Matrix classifyMatrix = NNClassifyHelper.buildMatrix(comparableImageDataList, null, null, false);
            // First column contains the classification label which is curretnly null - we don't really need it - we should find it!
            Matrix xCV = classifyMatrix.getColumns(2, -1);
            int[] predictedClasses=nn.getPredictedClasses(xCV);
            predictedClassesList.add(predictedClasses);
        }
        ExecuteWithRetries<PageData> executeWithRetries= new ExecuteWithRetries() {
            @Override
            protected PageData execute() {
                return toraRepository.getImageMetadata(psn-1).getPageData();
            }
        };

        PageData prevPageData=executeWithRetries.run(1000,180,true);
        ImageMetadata prevImageMetadata=toraRepository.getImageMetadata(psn-1);

        Page page=toraDataManager.searchPage(userProfileHolder.getUserProfile().getNosachType(),
                paginationProcessingRequest.getPsn(),
                prevPageData,
                predictedClassesList,
                0.8f,
                paginationProcessingRequest.getMaxLettersPerPage());
        prevImageMetadata.setPageData(prevPageData);
        toraRepository.saveImageMetadata(prevImageMetadata);
        ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
        if (toraRepository.getImageMetadata(psn+1)==null) { //last page
            page.getPageData().setNumOfLetters(toraDataManager.countPieceOfLetters(toraDataManager.getLettersFromCursor(userProfileHolder.getUserProfile().getNosachType(),page.getPageData(),null,paginationProcessingRequest.getMaxLettersPerPage())));
        }
        imageMetadata.setPageData(page.getPageData());
        toraRepository.saveImageMetadata(imageMetadata);

        logger.info(String.format("Classify Paging of Page %d done.",psn));
    }



    public void recursivePopulateTree(ComparableImageDataNode current,int currentIdx, List<ComparableImageData> comparableImageDataList) {
        if (currentIdx>=comparableImageDataList.size()) {
            return;
        }
        if (!CommonMethods.isEmpty(comparableImageDataList.get(currentIdx).getLetterIndications())) {
            for (LetterIndication letterIndication : comparableImageDataList.get(currentIdx).getLetterIndications()) {
                ComparableImageDataNode child=new ComparableImageDataNode(letterIndication.getComparableImageDataList().get(0));
                current.addChild(child);
                recursivePopulateTree(child,currentIdx+2,comparableImageDataList);
            }
        }
        ComparableImageDataNode child=new ComparableImageDataNode(comparableImageDataList.get(currentIdx));
        current.addChild(child);
        recursivePopulateTree(child,currentIdx+1,comparableImageDataList);
    }


    public void scanAndGetListOfLists(List<List<ComparableImageData>> listList, ComparableImageDataNode current, List<ComparableImageData> list) {
        if (!CommonMethods.isEmpty(current.getChildren())) {
            for (ComparableImageDataNode child : current.getChildren()) {
                List<ComparableImageData> newList;
                if (list==null) {
                    newList=new LinkedList();
                } else {
                    newList=new LinkedList<>(list);
                }
                newList.add(child.getData());
                scanAndGetListOfLists(listList,child,newList);
            }
        } else {
            listList.add(list);
        }
    }


    class ComparableImageDataNode {
        private ComparableImageData data = null;
        private List<ComparableImageDataNode> children = new ArrayList<>();
        private ComparableImageDataNode parent = null;

        private ComparableImageDataNode(ComparableImageData data) {
            this.data=data;
        }

        public ComparableImageDataNode addChild(ComparableImageDataNode child) {
            child.setParent(this);
            this.children.add(child);
            return child;
        }

        public List<ComparableImageDataNode> getChildren() {
            return children;
        }

        public ComparableImageData getData() {
            return data;
        }

        public void setData(ComparableImageData data) {
            this.data = data;
        }

        private void setParent(ComparableImageDataNode parent) {
            this.parent = parent;
        }

        public ComparableImageDataNode getParent() {
            return parent;
        }
    }
}
