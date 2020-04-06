package com.tora.backend.services.core;

import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.PostTrainProcessingConnector;
import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.*;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.exceptions.PageNotAlignedException;
import com.tora.backend.exceptions.PageNotLoadedException;
import com.tora.backend.image.nn.*;
import com.tora.backend.image.processing.ImageProcessing;
import com.tora.backend.image.processing.RotateProcessing;
import com.tora.backend.image.processing.ThresholdProcessing;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.core.ToraRepositoryConfiguration;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import com.tora.backend.services.helpers.ClassifyHelper;
import com.tora.backend.services.helpers.CorrectChanceHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.SerializationUtils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.time.OffsetDateTime;
import java.util.*;

import static com.tora.backend.common.profiles.ImageProcessingConstants.DB_FILES_PATH;
import static com.tora.backend.common.profiles.ImageProcessingConstants.MAX_LETTERS_FOR_PAGING_CLASSIFY;

/**
 * Created by SEGEVM on 7/16/2019.
 */
@Service
public class ToraServiceImpl implements ToraService {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    private final SecurityManagerInt securityManager;
    private final ToraDataManager toraDataManager;
    private final ThresholdProcessing thresholdProcessing;
    private final ImageProcessing imageProcessing;
    private final NNToraCharacterClassification nnToraCharacterClassification;
    private final ClassifyManager nnClassifyManager;
    private final ClassifyPaging nnClassifyPaging;
    private final ToraRepository toraRepository;
    private final UserProfileHolder userProfileHolder;
    private final ClassifyHelper classifyHelper;
    private final CorrectChanceHelper correctChanceHelper;
    private final RotateProcessing rotateProcessing;
    private final TrainProcessingConnector trainProcessingConnector;
    private final PostTrainProcessingConnector postTrainProcessingConnector;

    //private Map<String,Map<String,StatusUpdateRequest>> imageStatusCache=new ConcurrentHashMap<>();
    //private Map<String,TrainResults> trainStatusCache=new ConcurrentHashMap<>();

    @Autowired
    public ToraServiceImpl(final SecurityManagerInt securityManager,
                           final ToraDataManager toraDataManager,
                           final ThresholdProcessing thresholdProcessing,
                           final ImageProcessing imageProcessing,
                           final NNToraCharacterClassification nnToraCharacterClassification,
                           final ClassifyManager nnClassifyManager,
                           final ClassifyPaging nnClassifyPaging,
                           final ToraRepositoryConfiguration toraRepositoryConfiguration,
                           final UserProfileHolder userProfileHolder,
                           final ClassifyHelper classifyHelper,
                           final CorrectChanceHelper correctChanceHelper,
                           final RotateProcessing rotateProcessing,
                           final TrainProcessingConnector trainProcessingConnector,
                           final PostTrainProcessingConnector postTrainProcessingConnector) {
        this.securityManager=securityManager;
        this.toraDataManager=toraDataManager;
        this.thresholdProcessing=thresholdProcessing;
        this.imageProcessing=imageProcessing;
        this.nnToraCharacterClassification=nnToraCharacterClassification;
        this.nnClassifyManager = nnClassifyManager;
        this.nnClassifyPaging = nnClassifyPaging;
        this.toraRepository=toraRepositoryConfiguration.getToraRepository();
        this.userProfileHolder=userProfileHolder;
        this.classifyHelper=classifyHelper;
        this.correctChanceHelper=correctChanceHelper;
        this.rotateProcessing=rotateProcessing;
        this.trainProcessingConnector=trainProcessingConnector;
        this.postTrainProcessingConnector=postTrainProcessingConnector;
    }

    private String getUser() {
        return securityManager.getUserName();
    }

    @Override
    public void uploadImage(ImageProcessingRequest imageProcessingRequest) {
        NosachType nosachType = imageProcessingRequest.getNosachType();
        int psn = imageProcessingRequest.getPsn();
        BufferedImage image = CommonMethods.getBufferedImage(imageProcessingRequest.getImageBytes());
        Integer threshold = imageProcessingRequest.getThreshold();
        //boolean doClassify=imageProcessingRequest.isDoClassify();

        Page currentPage = toraDataManager.getToraPagesData(nosachType).get(psn);
        int defaultNumOfLines = toraDataManager.getToraData(nosachType).getNumOfLines();
        if (currentPage == null) {
            currentPage = new Page(psn, new PageData(null, null, null, -1, defaultNumOfLines, 0));
        }
        ImageMetadata imageMetadata = toraRepository.getImageMetadata(psn);
        if (imageMetadata != null) {
            PageData pageData = imageMetadata.getPageData();
            if (pageData != null) {
                currentPage.setPageData(pageData);
            } else {
                imageMetadata.setPageData(currentPage.getPageData());
            }
        } else {
            imageMetadata = new ImageMetadata(nosachType, psn);
            imageMetadata.setPageData(currentPage.getPageData());
        }
        userProfileHolder.setNosachType(nosachType);
        userProfileHolder.setNumOfLines(defaultNumOfLines);
        BufferedImage grayImage = thresholdProcessing.getGrayScale(image);
        if (threshold == null) {
            throw new RuntimeException("Not supported yet!");
        }
        processImage(grayImage,imageMetadata,threshold);
    }

    private void processImage(BufferedImage grayImage, ImageMetadata imageMetadata, int threshold) {
        BufferedImage image=thresholdProcessing.getThresholdImage(grayImage,threshold);
        int psn=imageMetadata.getPsn();
        image=rotateProcessing.splitRotateAndMergeImage(image,1, 60,imageMetadata.getPageData().getNumOfLines());

        List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(image,imageMetadata,false, false);
        //imageProcessingRequest.setImageBytes(CommonMethods.getImageBytes(image));

        UploadResponse uploadResponse=new UploadResponse(imageMetadata.getPsn(),comparableImageDataList,imageMetadata.getPageData().getNumOfLetters(),threshold);
        logger.info(String.format("Save Page %d With %d 'Letters'.",psn,comparableImageDataList.size()));
        toraRepository.saveUploadResponse(uploadResponse,psn);
        toraRepository.saveImageHolder(psn,new ImageHolder(image,grayImage));
        logger.info(String.format("Save Page %d META-DATA.",psn));
        imageMetadata.setAvgLetterWidth(userProfileHolder.getUserProfile().getAverageOfLetterWidth());
        imageMetadata.setMaxLetterHeight(userProfileHolder.getUserProfile().getMaxOfLetterHeight());
        imageMetadata.setThreshold(threshold);
        imageMetadata.setNumOfExpectedLetters(uploadResponse.getNumOfExpectedLetters());
        imageMetadata.setNumOfFetchLetters(uploadResponse.getListOfLetters().size());
        if (psn==1 && (imageMetadata.getPageData()==null || imageMetadata.getPageData().getHumashType()==null)) {
            PageData pageData=toraDataManager.getFirstPageData(imageMetadata.getNosachType());
            imageMetadata.setPageData(pageData);
        }
        toraRepository.saveImageMetadata(imageMetadata);
    }

    @Override
    public void preTrainPage(PreTrainRequest preTrainRequest) {
        logger.info(String.format("Pre Training %d",preTrainRequest.getPsn()));
        try {
            List<ComparableImageData> comparableImageDataList=getComparableImageDataList(preTrainRequest);
            List<ToraCharacter> toraItemList = getAllRepresentedLetters(preTrainRequest.getPsn(),
                    preTrainRequest.isFirstPage() && preTrainRequest.getPsn()==1,
                    preTrainRequest.getPageData(),
                    preTrainRequest.getNextPageData(),
                    preTrainRequest.getMaxLettersPerPage());
            if (CommonMethods.isEmpty(comparableImageDataList)) {
                this.updatePageTrainStatus(new TrainPageStatus(
                        preTrainRequest.getPsn(),
                        PageTrainStatusEnum.PAGE_LOAD_FAILED,
                        null,
                        0,
                        null));
                return;
            }
            Matrix trainMatrix=NNClassifyHelper.buildMatrix(comparableImageDataList, toraItemList, preTrainRequest.getSpecificLetters(), true, ImageAreasEnum.ALL);
            TrainRequest trainRequest=new TrainRequest(
                    preTrainRequest.getNumOfRequests(),
                    preTrainRequest.getPsn(),
                    SerializationUtils.serialize(trainMatrix),
                    preTrainRequest.getSpecificLetters(),
                    preTrainRequest.getNeuralNetworkEnum(),
                    preTrainRequest.getPart(),
                    preTrainRequest.getCrossValidationPercent(),
                    preTrainRequest.isOverride());

            toraRepository.insertPreTrainMatrix(trainRequest);

            trainProcessingConnector.publish(trainRequest);

            //TrainResults trainResults=nnToraCharacterClassification.train(trainRequest,comparableImageDataList,toraItemList);
            //this.updateTrainStatus(trainResults);

            //nnToraCharacterClassification.trainHeKuf(comparableImageDataList);

            //Calculate Statistics
            //updateAvgPointsStatistics(toraProfile);
            //toraRepository.saveTORAProfile(toraProfile);
            this.updatePageTrainStatus(new TrainPageStatus(
                    preTrainRequest.getPsn(),
                    PageTrainStatusEnum.PRE_TRAIN_SUCESS,
                    null,
                    0,
                    null));
            logger.info("Done Pre Training.");
        } catch (PageNotAlignedException e) {
            logger.warn(e.getMessage());
            TrainRequest trainRequest=new TrainRequest(
                    preTrainRequest.getNumOfRequests(),
                    preTrainRequest.getPsn(),
                    null,
                    preTrainRequest.getSpecificLetters(),
                    preTrainRequest.getNeuralNetworkEnum(),
                    preTrainRequest.getPart(),
                    preTrainRequest.getCrossValidationPercent(),
                    preTrainRequest.isOverride());

            toraRepository.insertPreTrainMatrix(trainRequest);
            trainProcessingConnector.publish(trainRequest);

            this.updatePageTrainStatus(new TrainPageStatus(
                    preTrainRequest.getPsn(),
                    PageTrainStatusEnum.PAGE_NOT_ALIGNED,
                    Arrays.asList(String.valueOf(e.getPsn())),
                    0,
                    null));
            return;
        }
        catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public void trainPages(TrainRequest trainRequest) {
        //Steps:
        //1. Get matrix from DB.
        //2. If not null - Merge request into matrix, else insert into DB
        //3. if counter=request.getNumOfRequests - train, else save merged matrix into DB.
        logger.info("Before fetch count from DB:"+OffsetDateTime.now().toString());
        int count=toraRepository.countMatrixTrainRequest();
        logger.info("After fetch count from DB:"+OffsetDateTime.now().toString());
        if (count==trainRequest.getNumOfRequests()) {
            List<byte[]> listOfMatrixBytes=toraRepository.getAllMatrixTrainRequest();
            Matrix matrix=null;
            logger.info("Before Merge Matrix:"+OffsetDateTime.now().toString());
            int iteration=1;
            for (byte[] matrixBytes : listOfMatrixBytes) {
                Matrix subMatrix=(Matrix)SerializationUtils.deserialize(matrixBytes);
                matrix=mergeMatrixRows(matrix,subMatrix);
                logger.info("Iteration: "+iteration+"   "+OffsetDateTime.now().toString());
                iteration++;
            }
            logger.info("After Merge Matrix:"+OffsetDateTime.now().toString());
            logger.info("Training...");
            try {
                PostTrainRequest postTrainRequest=nnToraCharacterClassification.train(trainRequest, matrix);
                postTrainProcessingConnector.publish(postTrainRequest);
            }catch (Exception e) {
                this.updateTrainResults(new TrainResults(
                        null,
                        null,
                        TrainStatusEnum.TRAIN_FAILED,
                        null,
                        0,
                        null,
                        CommonMethods.getMachineName()));
                logger.error(e.getMessage(),e);
            }
            logger.info("Done Training.");
        } else {
            logger.info("Skip Training. Waiting to all requests!");
            //TODO - in case of waiting to all requetss don;t send ack - wait for all and only then send ack! (use DB for this - add a column "ack" in matirx table)
        }
    }

    @Override
    public void postTrain(PostTrainRequest postTrainRequest) {
        double maxPrevResult=0;
        if (!postTrainRequest.isOverride()) {
            maxPrevResult = toraRepository.getMaxResultOfNeuralNetworks(postTrainRequest);
        }
        if (maxPrevResult<postTrainRequest.getCrossValidationResult()) {
            logger.info("Save Better NN, result: "+postTrainRequest.getCrossValidationResult());
            toraRepository.saveNeuralNetwork(postTrainRequest);
            Map<Integer, Double> mapPagesCoressValidation = postTrainRequest.getMapPagesCoressValidation();
            if (!CommonMethods.isEmpty(mapPagesCoressValidation)) {
                for (Integer pageNum : mapPagesCoressValidation.keySet()) {
                    this.updatePageTrainStatus(new TrainPageStatus(
                            pageNum,
                            PageTrainStatusEnum.PAGE_TRAIN_GOOD,
                            null,
                            mapPagesCoressValidation.get(pageNum),
                            null)
                    );
                }
            }
            this.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_SUCESS,
                    null,
                    postTrainRequest.getCrossValidationResult(),
                    null,
                    postTrainRequest.getHostId()));
        } else {
            logger.info("Found better NN in DB. Skipping...");
            this.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_BETTER_FOUND,
                    Arrays.asList(String.valueOf(maxPrevResult)),
                    postTrainRequest.getCrossValidationResult(),
                    null,
                    postTrainRequest.getHostId()));
        }
    }

    /*private Matrix merge2Matrix(Matrix matrixBytes1, byte[] matrixBytes2) {

        Matrix matrix2=(Matrix)SerializationUtils.deserialize(matrixBytes2);
        Matrix matrix=mergeMatrixRows(matrix1,matrix2);
        return matrix;
    }*/


    private Matrix mergeMatrixRows(Matrix m1, Matrix m2) {
        if (m1==null) {
            return m2.copy();
        }
        if(m1.numColumns() != m2.numColumns()) {
            throw new IndexOutOfBoundsException("A.numColumns != B.numColumns (" + m1.numColumns() + " != " + m2.numColumns() + ")");
        } else {
            Matrix m3 = new Matrix(m1.numRows()+m2.numRows(), m2.numColumns());
            double[] target=m3.getData();
            int destPosition=0;
            for (int col=0;col<m1.numColumns();col++) {
                double[] dataCol1 = m1.getCol(col);
                double[] dataCol2 = m2.getCol(col);
                System.arraycopy(dataCol1, 0, target, destPosition, dataCol1.length);
                destPosition+=dataCol1.length;
                System.arraycopy(dataCol2, 0, target, destPosition, dataCol2.length);
                destPosition+=dataCol2.length;
            }
            return m3;
        }
    }

    @Override
    public List<ClassifyResponse> getClassifyResults(List<Integer> psnList) {
        List<ClassifyResponse> classifyResponseList = new ArrayList<>();
        for (int psn : psnList) {
            ClassifyResponse classifyResponse=toraRepository.getClassifyResponse(psn);
            if (classifyResponse!=null) {
                classifyResponseList.add(classifyResponse);
            }
        }
        return classifyResponseList;
    }

    public void classifyPage(ClassifyProcessingRequest classifyProcessingRequest) {
        logger.info(String.format("Classify page %d...",classifyProcessingRequest.getPsn()));
        try {
            //ImageHolder imageHolder=new ImageHolder(CommonMethods.getBufferedImage(classifyProcessingRequest.getImageBytes()));
            List<LetterResponse> pageLetterResponses=null;
            //pageLetterResponses=nnClassifyManager.classifyHeQuf(toraProfile, psn, image, comparableImageDataList);
            List<ToraCharacter> toraItemList = getAllRepresentedLetters(classifyProcessingRequest.getPsn(),false,null,null, -1);
            pageLetterResponses = nnClassifyManager.classify(classifyProcessingRequest,toraItemList);
            //toraDataManager.printResults(pageLetterResponses);
            List<LetterResponse> newLetterResponses=new ArrayList<>();
            for (LetterResponse letterResponse : pageLetterResponses) {
                /*if (!letterResponse.getClassified().equals(letterResponse.getTrained())) {
                    DuelToraChar duelToraChar=classifyHelper.getDuelToraChar(letterResponse);
                    if (duelToraChar!=null) {
                        ToraCharacterType newClassified=duelToraChar.solve(toraProfile.getMapOfMapAvgPoints());
                        if (newClassified!=null) {
                            letterResponse.setClassified(newClassified);
                        }
                    }
                }*/
                if (!letterResponse.getClassified().equals(letterResponse.getTrained()) || !letterResponse.getResponseLetterReasonText().equals(ResponseLetterReasonEnum.WRONG_LETTER.toString()))
                {
                    //if (!correctChanceHelper.canFilterOut(letterResponse)) {
                        newLetterResponses.add(letterResponse);
                    //}
                }
            }

            logger.info("Done Classify. Check Results.");
            int psn=classifyProcessingRequest.getPsn();
            ClassifyResponse classifyResponse=new ClassifyResponse(psn);
            classifyResponse.setLetterResponses(newLetterResponses);
            PageData pageData=toraRepository.getImageMetadata(psn).getPageData();
            //classifyResponse.setPagePrefix(toraDataManager.getPagePrefix(userProfileHolder.getUserProfile().getNosachType(),pageData));
            classifyResponse.setPagePrefix(toraDataManager.getSectionText(userProfileHolder.getUserProfile().getNosachType(),pageData,0,pageData.getFirstLineSize()));
            toraRepository.saveClassifyResponse(psn,classifyResponse);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public void classifyPagination(PaginationProcessingRequest paginationProcessingRequest) {
        int psn=paginationProcessingRequest.getPsn();
        populateUserProfile(psn);
        paginationProcessingRequest.setComparableImageDataList(
                toraRepository.getUploadResponse(psn,null)
                    .getListOfLetters()
                    .subList(0,MAX_LETTERS_FOR_PAGING_CLASSIFY));
        Page page=toraDataManager.getToraPagesData(userProfileHolder.getUserProfile().getNosachType()).get(psn);
        if (page!=null && page.getPageData().getHumashType()!=null && page.getPageData().getPerekType()!=null && page.getPageData().getPasukType()!=null && page.getPageData().getWordIndex()>-1) {
            ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
            imageMetadata.setPageData(page.getPageData());
            toraRepository.saveImageMetadata(imageMetadata);
            ImageMetadata prevImageMetadata=toraRepository.getImageMetadata(psn-1);
            if (prevImageMetadata!=null && prevImageMetadata.getPageData()!=null) {
                prevImageMetadata.getPageData().setNumOfLetters(toraDataManager.countPieceOfLetters(toraDataManager.getLettersFromCursor(
                        userProfileHolder.getUserProfile().getNosachType(),
                        prevImageMetadata.getPageData(),
                        page.getPageData(),
                        paginationProcessingRequest.getMaxLettersPerPage())));
                toraRepository.saveImageMetadata(prevImageMetadata);
            }
        } else {
            if (paginationProcessingRequest.getPsn()>1) {
                try {
                    nnClassifyPaging.classifyPagination(paginationProcessingRequest);
                } catch (Exception e) {
                    e.printStackTrace();
                    throw new RuntimeException(e);
                }
            }
        }
        updateActionStatus(new StatusUpdateRequest(
            psn,
            ImageStatusEnum.PAGE_PAGINATION_SUCCESS));
    }

    @Override
    public List<LetterImageInfo> getLetters(NosachType nosachType, Integer letterId, Integer letterCount, List<Integer> excludePages) {
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getUser());
        File path=new File(pagePath);
        List<LetterImageInfo> lettersList=new LinkedList<>();
        int letterCounter=0;
        for (File file : path.listFiles()) {
            if (file.getName().startsWith("classify_")) {
                System.out.println(file.getName());
                Integer psn=Integer.parseInt(file.getName().replaceFirst("classify_(.*).obj","$1"));
                if (excludePages!=null && excludePages.contains(psn)) {
                    continue;
                }
                List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn,null).getListOfLetters();
                PageData pageData=this.getImageMetadata(psn).getPageData();
                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    /*if (comparableImageData.getRepresentCharacter()!=null &&
                            comparableImageData.getRepresentCharacter().getLetterIndex()==letterId) {*/
                        LetterImageInfo letterImageInfo=new LetterImageInfo();
                        letterImageInfo.setImage(comparableImageData.getImage());
                        letterImageInfo.setUuid(comparableImageData.getUuid());
                        LetterPlaceResponse letterPlaceResponse=toraDataManager.getLetterPlaceResponse(nosachType,pageData,comparableImageData.getItemIdxInPage());
                        letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
                        lettersList.add(letterImageInfo);
                        letterCounter++;
                        if (letterCounter==letterCount) {
                            return lettersList;
                        }
                    //}
                }
            }
        }
        return lettersList;
    }

    private List<ToraCharacter> getAllRepresentedLetters(int psn, boolean firstPage,PageData pageData, PageData nextPageData, int maxLettersPerPage) {
        ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
        if (imageMetadata==null) {
            updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_NOT_LOADED));
            throw new PageNotLoadedException(psn,"Page not loaded yet!");
        }
        NosachType nosachType=imageMetadata.getNosachType();
        Page currentPage=toraDataManager.getToraPagesData(nosachType).get(psn);
        if (firstPage && (currentPage==null || CommonMethods.isEmpty(currentPage.getPageItemListNoSpaces()))) {
            return toraDataManager.getEstimateFirstPageLetters(nosachType,maxLettersPerPage);
        } else {
            if (currentPage==null || CommonMethods.isEmpty(currentPage.getPageItemListNoSpaces())) {
                ImageMetadata nextImageData=this.getImageMetadata(psn+1);
                if (nextPageData==null && nextImageData!=null && nextImageData.getPageData()!=null) {
                    nextPageData=nextImageData.getPageData();
                }
                if (imageMetadata.getPageData()!=null) {
                    return toraDataManager.getLettersFromCursor(nosachType,imageMetadata.getPageData(),nextPageData,imageMetadata.getPageData().getNumOfLetters());
                } else {
                    if (pageData!=null && nextImageData!=null) {
                        return toraDataManager.getLettersFromCursor(nosachType,pageData,nextPageData,-1);
                    } else {
                        throw new RuntimeException(String.format("Missing Page %d Data!", psn));
                    }
                }

            } else {
                return currentPage.getPageItemListNoSpaces();
            }
        }
    }



    private List<ComparableImageData> getComparableImageDataList(PreTrainRequest trainRequest) {
        logger.info(String.format("Load Letters Of page: %d", trainRequest.getPsn()));
        return toraRepository.getUploadResponse(trainRequest.getPsn(), trainRequest.getSpecificLetters()).getListOfLetters();
    }

    /*private List<ComparableImageData> getComparableImageDataListWithSelector(TrainRequest trainRequest) {
        Integer letterCount = trainRequest.getMaxPerLetter();
        List<Integer> includePages = new ArrayList<>(trainRequest.getIncludePages());

        List<ComparableImageData> allComparableImageDataList=new LinkedList<>();
        Map<String,List<ComparableImageData>> mapHelper=new HashMap<>();
        for (int psn : includePages) {
            logger.info(String.format("Load Letters Of page: %d",psn));
            List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn,trainRequest.getSpecificLetters()).getListOfLetters();
            for (ComparableImageData comparableImageData : comparableImageDataList) {
                if (comparableImageData.getRepresentCharacter() != null) {
                    String letterKey = comparableImageData.getRepresentCharacter().toString();
                    List<ComparableImageData> comparableImageDataListHelper;
                    if (!mapHelper.containsKey(letterKey)) {
                        comparableImageDataListHelper = new LinkedList<>();
                        mapHelper.put(letterKey, comparableImageDataListHelper);
                    } else {
                        comparableImageDataListHelper = mapHelper.get(letterKey);
                        if (comparableImageDataListHelper.size() == letterCount) {
                            continue;
                        }
                    }
                    comparableImageDataListHelper.add(comparableImageData);
                    //addIntoStatisticsMap(toraProfile, comparableImageData);
                }
            }
        }
        for (String key : mapHelper.keySet()) {
            allComparableImageDataList.addAll(mapHelper.get(key));
        }
        return allComparableImageDataList;
    }*/

    /*private void addIntoStatisticsMap(TORAProfile toraProfile, ComparableImageData comparableImageData) {
        Map<ToraCharacterType,Map<PointEnum,java.util.List<Point>>> mapOfMapListPoints=toraProfile.getMapOfMapListPoints();
        if (mapOfMapListPoints==null) {
            mapOfMapListPoints=new HashMap();
        }
        Map<PointEnum,Point> points=classifyHelper.getPoints(comparableImageData.getImage());
        Map<PointEnum,java.util.List<Point>> mapListPoints;
        if (mapOfMapListPoints.containsKey(comparableImageData.getRepresentCharacter())) {
            mapListPoints=mapOfMapListPoints.get(comparableImageData.getRepresentCharacter());
        } else {
            mapListPoints=new HashMap();
            mapOfMapListPoints.put(comparableImageData.getRepresentCharacter(),mapListPoints);
        }
        for (PointEnum pointEnum : points.keySet()) {
            java.util.List<Point> pointsList;
            if (mapListPoints.containsKey(pointEnum)) {
                pointsList=mapListPoints.get(pointEnum);
            } else {
                pointsList=new ArrayList<>();
                mapListPoints.put(pointEnum,pointsList);
            }
            pointsList.add(points.get(pointEnum));
        }
        toraProfile.setMapOfMapListPoints(mapOfMapListPoints);
    }

    private void updateAvgPointsStatistics(TORAProfile toraProfile) {
        Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints=new HashMap();
        Map<ToraCharacterType, Map<PointEnum, List<Point>>> mapOfMapListPoints=toraProfile.getMapOfMapListPoints();
        for (ToraCharacterType toraCharacterType : mapOfMapListPoints.keySet()) {
            Map<PointEnum, Point> mapAvgPoints=new HashMap();
            Map<PointEnum, List<Point>> mapListPoints=mapOfMapListPoints.get(toraCharacterType);
            for (PointEnum pointEnum : mapListPoints.keySet()) {
                java.util.List<Point> points=mapListPoints.get(pointEnum);
                int sumX=0;
                int sumY=0;
                for (Point p : points) {
                    sumX+=p.getX();
                    sumY+=p.getY();
                }
                Point avgPoint=new Point(sumX/points.size(),sumY/points.size());
                mapAvgPoints.put(pointEnum,avgPoint);
            }
            mapOfMapAvgPoints.put(toraCharacterType,mapAvgPoints);
        }
        toraProfile.setMapOfMapAvgPoints(mapOfMapAvgPoints);
    }*/



    @Override
    public Map<String,List<LetterImageInfo>> getLetters(NosachType nosachType, Integer letterCount, List<Integer> excludePages, List<Integer> includePages) {
        return null;
    }

    @Override
    public List<LetterImageInfo> getLetters(NosachType nosachType, Integer psn) {
        List<LetterImageInfo> lettersList=new LinkedList<>();
        //TORAProfile toraProfile=toraRepository.getTORAProfile();
        List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn,null).getListOfLetters();
        PageData pageData=this.getImageMetadata(psn).getPageData();
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            LetterImageInfo letterImageInfo = new LetterImageInfo();
            letterImageInfo.setImage(comparableImageData.getImage());
            letterImageInfo.setUuid(comparableImageData.getUuid());
            //letterImageInfo.setToraCharacterType(comparableImageData.getRepresentCharacter());
            //TODO - Nosach should come from user input
            if (pageData!=null) {
                LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(nosachType, pageData, comparableImageData.getItemIdxInPage());
                letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
            }
            lettersList.add(letterImageInfo);
        }
        return lettersList;
    }

    @Override
    public void updateActionStatus(StatusUpdateRequest statusUpdateRequest) {
        toraRepository.saveStatusUpdateRequest(statusUpdateRequest);
    }

    @Override
    public void updatePageTrainStatus(TrainPageStatus trainPageStatus) {
        toraRepository.saveTrainPageStatus(trainPageStatus);
    }

    @Override
    public void updateTrainResults(TrainResults trainResults) {
        toraRepository.saveTrainResults(trainResults);
    }

    @Override
    public List<StatusUpdateRequest> getUserImagesStatus() {
        return toraRepository.getUpdateRequestList();//imageStatusCache.get(getUser());
    }

    @Override
    public Map<String,TrainResults> getUserTrainResult() {
        return toraRepository.getTrainResults();
    }

    @Override
    public List<TrainPageStatus> getUserTrainPageStatus() {
        return toraRepository.getTrainPageStatus();
    }

    @Override
    public ImageMetadata getImageMetadata(int psn) {
        return toraRepository.getImageMetadata(psn);
    }


    private String getStatusKey(int psn, NosachType nosachType) {
        String key=String.format("%d#%s",psn,nosachType.toString());
        return key;
    }

    @Override
    public void populateUserProfile(int psn) {
        ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
        if (imageMetadata!=null && imageMetadata.getNosachType()!=null) {
            userProfileHolder.setNosachType(imageMetadata.getNosachType());
            userProfileHolder.setAverageOfLetterWidth(imageMetadata.getAvgLetterWidth());
            userProfileHolder.setMaxOfLetterHeight(imageMetadata.getMaxLetterHeight());
        } else {
            updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_NOT_LOADED));
            throw new PageNotLoadedException(psn,"Page not loaded yet!");
        }
    }

    @Override
    public List<Integer> getBadPages() {
        return toraRepository.getBadPages();
    }

    @Override
    public void fineThresholdTuning(FineTuningRequest fineTuningRequest) {
        int psn=fineTuningRequest.getPsn();
        BufferedImage grayImage=toraRepository.getImageHolder(psn).getOrigImage();
        ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
        int threshold=thresholdProcessing.getFineThresholdImage(grayImage,imageMetadata,fineTuningRequest);
        logger.info(String.format("Best threshold: %d",threshold));
        processImage(grayImage,imageMetadata,threshold);
    }
}
