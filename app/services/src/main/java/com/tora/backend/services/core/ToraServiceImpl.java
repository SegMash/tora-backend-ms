package com.tora.backend.services.core;

import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.PostTrainProcessingConnector;
import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.ToraItem;
import com.tora.backend.domain.model.enums.*;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.exceptions.PageNotAlignedException;
import com.tora.backend.exceptions.PageNotLoadedException;
import com.tora.backend.image.nn.ClassifyManager;
import com.tora.backend.image.nn.ImageAreasEnum;
import com.tora.backend.image.nn.NNClassifyHelper;
import com.tora.backend.image.nn.NNToraCharacterClassification;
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
    public UploadResponse uploadImage(ImageProcessingRequest imageProcessingRequest) {
        NosachType nosachType=imageProcessingRequest.getNosachType();
        int psn=imageProcessingRequest.getPsn();
        BufferedImage image=CommonMethods.getBufferedImage(imageProcessingRequest.getImageBytes());
        Integer threshold=imageProcessingRequest.getThreshold();
        //boolean doClassify=imageProcessingRequest.isDoClassify();

        Page currentPage=toraDataManager.getToraPagesData(nosachType).get(psn);
        userProfileHolder.setNosachType(nosachType);
        userProfileHolder.setNumOfLines(toraDataManager.getToraData(nosachType).getNumOfLines());

        BufferedImage grayImage=thresholdProcessing.getGrayScale(image);
        if (threshold==null) {
            threshold = thresholdProcessing.getFineThresholdImage(grayImage, currentPage);
        }
        if (threshold==null) {
            threshold=115;
        }
        image=thresholdProcessing.getThresholdImage(grayImage,threshold,currentPage);

        image=rotateProcessing.splitRotateAndMergeImage(image,1, 60,currentPage.getPageData().getNumOfLines());

        List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(image,currentPage,false, false);
        imageProcessingRequest.setImageBytes(CommonMethods.getImageBytes(image));

        UploadResponse uploadResponse=new UploadResponse(psn,comparableImageDataList,currentPage.getNumOfLetters(),threshold);
        logger.info("Save Page "+currentPage.getPageIndex()+" Should has: "+currentPage.getNumOfLetters()+" Letters");
        //if (!doClassify) { //לשמור מידע לאימון עתידי
            toraRepository.saveUploadResponse(uploadResponse,psn);
            toraRepository.saveImageHolder(psn,new ImageHolder(image));
        //}
        return uploadResponse;    }

    @Override
    public void preTrainPage(PreTrainRequest preTrainRequest) {
        logger.info(String.format("Pre Training %d",preTrainRequest.getPsn()));
        try {
            List<ComparableImageData> comparableImageDataList=getComparableImageDataList(preTrainRequest);
            List<ToraItem> toraItemList = getAllRepresentedLetters(preTrainRequest.getPsn());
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
                    preTrainRequest.getSpecificLetters());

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
            logger.error(e.getMessage());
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
                PostTrainRequest postTrainRequest=nnToraCharacterClassification.train(matrix, trainRequest.getSpecificLetters());
                postTrainProcessingConnector.publish(postTrainRequest);
                this.updateTrainResults(new TrainResults(
                        null,
                        null,
                        TrainStatusEnum.TRAIN_SUCESS,
                        null,
                        0,
                        null));
            }catch (Exception e) {
                this.updateTrainResults(new TrainResults(
                        null,
                        null,
                        TrainStatusEnum.TRAIN_FAILED,
                        null,
                        0,
                        null));
            }
            logger.info("Done Training.");
        } else {
            logger.info("Skip Training. Waiting to all requests!");
        }
    }

    @Override
    public void postTrain(PostTrainRequest postTrainRequest) {
        double maxPrevResult=toraRepository.getMaxResultOfNeuralNetworks(postTrainRequest);
        if (maxPrevResult<postTrainRequest.getCrossValidationResult()) {
            logger.info("Save Better NN, result: "+postTrainRequest.getCrossValidationResult());
            toraRepository.saveNeuralNetwork(postTrainRequest);
        } else {
            logger.info("Found better NN in DB. Skipping...");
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
        //TORAProfile toraProfile=toraRepository.getTORAProfile();
        //userProfileHolder.setNosachType(toraProfile.getNosachType());
        logger.info("Classify...");
        try {
            //ImageHolder imageHolder=new ImageHolder(CommonMethods.getBufferedImage(classifyProcessingRequest.getImageBytes()));
            List<LetterResponse> pageLetterResponses=null;
            //pageLetterResponses=nnClassifyManager.classifyHeQuf(toraProfile, psn, image, comparableImageDataList);
            List<ToraItem> toraItemList = getAllRepresentedLetters(classifyProcessingRequest.getPsn());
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
            classifyResponse.setPagePrefix(toraDataManager.getPagePrefix(userProfileHolder.getUserProfile().getNosachType(),psn));
            toraRepository.saveClassifyResponse(psn,classifyResponse);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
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
                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    if (comparableImageData.getRepresentCharacter()!=null &&
                            comparableImageData.getRepresentCharacter().getLetterIndex()==letterId) {
                        LetterImageInfo letterImageInfo=new LetterImageInfo();
                        letterImageInfo.setImage(comparableImageData.getImage());
                        letterImageInfo.setUuid(comparableImageData.getUuid());
                        LetterPlaceResponse letterPlaceResponse=toraDataManager.getLetterPlaceResponse(nosachType,comparableImageData.getPsn(),comparableImageData.getItemIdxInPage());
                        letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
                        lettersList.add(letterImageInfo);
                        letterCounter++;
                        if (letterCounter==letterCount) {
                            return lettersList;
                        }
                    }
                }
            }
        }
        return lettersList;
    }


    private List<ToraItem> getAllRepresentedLetters(int psn) {
        List<ToraItem> allToraItems=new LinkedList<>();
        ImageMetadata imageMetadata=toraRepository.getImageMetadata(psn);
        if (imageMetadata==null) {
            updateUploadStatus(new StatusUpdateRequest(
                    new ImageMetadata(
                            psn,
                            userProfileHolder.getUserProfile().getNosachType(),
                            0,
                            0),
                    ImageStatusEnum.PAGE_NOT_LOADED));
            throw new PageNotLoadedException(psn,"Page not loaded yet!");
        }
        NosachType nosachType=imageMetadata.getNosachType();
        Page currentPage=toraDataManager.getToraPagesData(nosachType).get(psn);
        allToraItems.addAll(currentPage.getPageItemListNoSpaces());
        return allToraItems;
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
        //TORAProfile toraProfile=toraRepository.getTORAProfile();
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getUser());
        File path=new File(pagePath);
        Map<String,List<LetterImageInfo>> lettersMap=new HashMap<>();
        for (File file : path.listFiles()) {
            if (file.getName().startsWith("classify_")) {
                System.out.println(file.getName());
                Integer psn = Integer.parseInt(file.getName().replaceFirst("classify_(.*).obj", "$1"));
                if (excludePages!=null && excludePages.contains(psn)) {
                    continue;
                }
                if (includePages!=null && !includePages.contains(psn)) {
                    continue;
                }
                List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn,null).getListOfLetters();
                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    if (comparableImageData.getRepresentCharacter() != null) {
                        LetterImageInfo letterImageInfo = new LetterImageInfo();
                        letterImageInfo.setImage(comparableImageData.getImage());
                        letterImageInfo.setUuid(comparableImageData.getUuid());
                        letterImageInfo.setToraCharacterType(comparableImageData.getRepresentCharacter());
                        LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(nosachType, comparableImageData.getPsn(), comparableImageData.getItemIdxInPage());
                        letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
                        List<LetterImageInfo> letterImageInfoList;
                        String letterKey = comparableImageData.getRepresentCharacter().toString();
                        if (!lettersMap.containsKey(letterKey)) {
                            letterImageInfoList = new LinkedList<>();
                            lettersMap.put(letterKey, letterImageInfoList);
                        } else {
                            letterImageInfoList = lettersMap.get(letterKey);
                            if (letterImageInfoList.size() == letterCount) {
                                continue;
                            }
                        }
                        letterImageInfoList.add(letterImageInfo);
                    }
                }
            }
        }
        return lettersMap;
    }

    @Override
    public List<LetterImageInfo> getLetters(NosachType nosachType, Integer psn) {
        List<LetterImageInfo> lettersList=new LinkedList<>();
        //TORAProfile toraProfile=toraRepository.getTORAProfile();
        List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn,null).getListOfLetters();
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            LetterImageInfo letterImageInfo = new LetterImageInfo();
            letterImageInfo.setImage(comparableImageData.getImage());
            letterImageInfo.setUuid(comparableImageData.getUuid());
            letterImageInfo.setToraCharacterType(comparableImageData.getRepresentCharacter());
            //TODO - Nosach should come from user input
            LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(nosachType, comparableImageData.getPsn(), comparableImageData.getItemIdxInPage());
            letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
            lettersList.add(letterImageInfo);
        }
        return lettersList;
    }

    @Override
    public void updateUploadStatus(StatusUpdateRequest statusUpdateRequest) {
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
    public TrainResults getUserTrainResult() {
        return toraRepository.getTrainResults();
    }

    @Override
    public List<TrainPageStatus> getUserTrainPageStatus() {
        return toraRepository.getTrainPageStatus();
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
            updateUploadStatus(new StatusUpdateRequest(
                    new ImageMetadata(
                            psn,
                            userProfileHolder.getUserProfile().getNosachType(),
                            0,
                            0),
                    ImageStatusEnum.PAGE_NOT_LOADED));
            throw new PageNotLoadedException(psn,"Page not loaded yet!");
        }
    }
}
