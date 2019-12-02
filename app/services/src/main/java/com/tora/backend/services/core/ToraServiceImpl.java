package com.tora.backend.services.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ResponseLetterReasonEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.image.nn.ClassifyManager;
import com.tora.backend.image.nn.NNToraCharacterClassification;
import com.tora.backend.image.processing.ImageProcessing;
import com.tora.backend.image.processing.ThresholdProcessing;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import com.tora.backend.services.helpers.ClassifyHelper;
import com.tora.backend.services.helpers.CorrectChanceHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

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

    @Autowired
    public ToraServiceImpl(final SecurityManagerInt securityManager,
                           final ToraDataManager toraDataManager,
                           final ThresholdProcessing thresholdProcessing,
                           final ImageProcessing imageProcessing,
                           final NNToraCharacterClassification nnToraCharacterClassification,
                           final ClassifyManager nnClassifyManager,
                           final ToraRepository toraRepository,
                           final UserProfileHolder userProfileHolder,
                           final ClassifyHelper classifyHelper,
                           final CorrectChanceHelper correctChanceHelper) {
        this.securityManager=securityManager;
        this.toraDataManager=toraDataManager;
        this.thresholdProcessing=thresholdProcessing;
        this.imageProcessing=imageProcessing;
        this.nnToraCharacterClassification=nnToraCharacterClassification;
        this.nnClassifyManager = nnClassifyManager;
        this.toraRepository=toraRepository;
        this.userProfileHolder=userProfileHolder;
        this.classifyHelper=classifyHelper;
        this.correctChanceHelper=correctChanceHelper;
    }

    private String getTenant() {
        return securityManager.getUserName();
    }

    @Override
    public UploadResponse uploadImage(NosachType nosachType, BufferedImage image, int psn, Integer threshold, boolean doClassify) {
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        if (null==toraProfile) {
            toraProfile=new TORAProfile(nosachType,0, userProfileHolder.getUserProfile().getAverageOfLetterWidth());
        }
        Page currentPage=toraDataManager.getToraPagesData(nosachType).get(psn);
        userProfileHolder.setNosachType(nosachType);
        userProfileHolder.setNumOfLines(toraDataManager.getToraData(nosachType).getNumOfLines());

        BufferedImage grayImage=thresholdProcessing.getGrayScale(image);
        if (threshold==null) {
            threshold = thresholdProcessing.getFineThresholdImage(toraProfile, grayImage, currentPage);
        }
        if (threshold==null) {
            threshold=115;
        }
        image=thresholdProcessing.getThresholdImage(grayImage,threshold,currentPage);

        //toraProfile.setImageScale(image.getWidth()/1000+1);

        //remove tags
        //image=imageProcessing.removeTags(image);

        List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(image,currentPage,false, false);
        toraRepository.saveTORAProfile(toraProfile);
        UploadResponse uploadResponse=new UploadResponse(psn,comparableImageDataList,currentPage.getNumOfLetters(),threshold);
        logger.info("Save Page "+currentPage.getPageIndex()+" Should has: "+currentPage.getNumOfLetters()+" Letters");
        //Note: in case of "doClassify" - no need to save images into DB.
        ImageHolder imageHolder=new ImageHolder(image);
        toraRepository.saveImage(psn, imageHolder,doClassify);
        toraRepository.saveUploadResponse(uploadResponse,psn);
        if (doClassify) {
            this.classifyPage(psn, comparableImageDataList);
        }
        return uploadResponse;
    }

    @Override
    public void trainPages(List<String> lettersList, int maxPerLetter, List<Integer> excludePages, List<Integer> includePages) {
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        logger.info("Training...");
        try {

            if (lettersList==null) {
                List<ComparableImageData> comparableImageDataList=getComparableImageDataList(toraProfile, maxPerLetter,excludePages, includePages);
                nnToraCharacterClassification.train(comparableImageDataList);
                //nnToraCharacterClassification.trainHeKuf(comparableImageDataList);
            } else {
                //TODO
            }
            //Calculate Statistics
            updateAvgPointsStatistics(toraProfile);
            toraRepository.saveTORAProfile(toraProfile);
            logger.info("Done Training. Check Results.");
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<ClassifyResponse> classifyPages(List<Integer> psnList, boolean fetchOnly) {
        //TODO - remove this
        int[] trainPages=new int[] {1,3,4,7,11,13,14,15,17,20,26,29,36,39,40,47,57,211,213,214,217,218,222};
        List<Integer> pagesList = Arrays.stream(trainPages).boxed().collect(Collectors.toList());
        List<ClassifyResponse> classifyResponseList=new LinkedList<>();
        for (int psn : psnList) {
            if (pagesList.contains(psn)) {
                continue;
            }
            //if (!CommonMethods.isEmpty(uploadResponse.getListOfLetters()) && CommonMethods.isEmpty(uploadResponse.getLetterResponses())) {
            ClassifyResponse classifyResponse;
            if (fetchOnly) {
                classifyResponse=toraRepository.getClassifyResponse(psn);
            } else {
                logger.info(String.format("Classify page %d...",psn));
                UploadResponse uploadResponse = toraRepository.getUploadResponse(psn);
                if (uploadResponse==null) {
                    //throw new RuntimeException("Missing image data file");
                    continue;
                }
                classifyResponse=classifyPage(psn, uploadResponse.getListOfLetters());
            }
            if (classifyResponse!=null && !CommonMethods.isEmpty(classifyResponse.getRestResponse())) {
                classifyResponseList.add(classifyResponse);
            }
        }
        return classifyResponseList;
    }


    public ClassifyResponse classifyPage(int psn, List<ComparableImageData> comparableImageDataList) {
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        userProfileHolder.setNosachType(toraProfile.getNosachType());
        logger.info("Classify...");
        try {
            ImageHolder imageHolder=toraRepository.getImage(psn);
            List<LetterResponse> pageLetterResponses=null;
            //pageLetterResponses=nnClassifyManager.classifyHeQuf(toraProfile, psn, image, comparableImageDataList);
            pageLetterResponses = nnClassifyManager.classify(toraProfile, psn, imageHolder, comparableImageDataList);
            toraDataManager.printResults(pageLetterResponses);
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
                    if (!correctChanceHelper.canFilterOut(letterResponse)) {
                        newLetterResponses.add(letterResponse);
                    }
                }
            }

            logger.info("Done Classify. Check Results.");
            ClassifyResponse classifyResponse=new ClassifyResponse(psn);
            classifyResponse.setLetterResponses(newLetterResponses);
            classifyResponse.setPagePrefix(toraDataManager.getPagePrefix(toraProfile.getNosachType(),psn));
            toraRepository.saveClassifyResponse(psn,classifyResponse);
            return classifyResponse;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<LetterImageInfo> getLetters(Integer letterId, Integer letterCount, List<Integer> excludePages) {
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getTenant());
        File path=new File(pagePath);
        List<LetterImageInfo> lettersList=new LinkedList<>();
        int letterCounter=0;
        for (File file : path.listFiles()) {
            if (file.getName().startsWith("classify_")) {
                System.out.println(file.getName());
                Integer psn=Integer.parseInt(file.getName().replaceFirst("classify_(.*).obj","$1"));
                if (excludePages.contains(psn)) {
                    continue;
                }
                List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn).getListOfLetters();
                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    if (comparableImageData.getRepresentCharacter()!=null &&
                            comparableImageData.getRepresentCharacter().getLetterIndex()==letterId) {
                        LetterImageInfo letterImageInfo=new LetterImageInfo();
                        letterImageInfo.setImage(comparableImageData.getImage());
                        letterImageInfo.setUuid(comparableImageData.getUuid());
                        LetterPlaceResponse letterPlaceResponse=toraDataManager.getLetterPlaceResponse(toraProfile.getNosachType(),comparableImageData.getPsn(),comparableImageData.getItemIdxInPage());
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



    private List<ComparableImageData> getComparableImageDataList(TORAProfile toraProfile, Integer letterCount, List<Integer> excludePages, List<Integer> includePages) {
        String filePrefix="upload";
        List<ComparableImageData> allComparableImageDataList=new LinkedList<>();
        Map<String,List<ComparableImageData>> mapHelper=new HashMap<>();
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getTenant());
        File path=new File(pagePath);
        for (File file : path.listFiles()) {
            if (file.getName().startsWith(filePrefix+"_")) {
                System.out.println(file.getName());
                Integer psn=Integer.parseInt(file.getName().replaceFirst(filePrefix+"_(.*).obj","$1"));
                if (excludePages.contains(psn)) {
                    continue;
                }
                if (!includePages.contains(psn)) {
                    continue;
                }
                List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn).getListOfLetters();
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
                        addIntoStatisticsMap(toraProfile, comparableImageData);
                    }
                }

            }
        }
        for (String key : mapHelper.keySet()) {
            allComparableImageDataList.addAll(mapHelper.get(key));
        }
        return allComparableImageDataList;
    }

    private void addIntoStatisticsMap(TORAProfile toraProfile, ComparableImageData comparableImageData) {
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
    }



    @Override
    public Map<String,List<LetterImageInfo>> getLetters(Integer letterCount, List<Integer> excludePages, List<Integer> includePages) {
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getTenant());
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
                List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn).getListOfLetters();
                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    if (comparableImageData.getRepresentCharacter() != null) {
                        LetterImageInfo letterImageInfo = new LetterImageInfo();
                        letterImageInfo.setImage(comparableImageData.getImage());
                        letterImageInfo.setUuid(comparableImageData.getUuid());
                        letterImageInfo.setToraCharacterType(comparableImageData.getRepresentCharacter());
                        LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(toraProfile.getNosachType(), comparableImageData.getPsn(), comparableImageData.getItemIdxInPage());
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
    public List<LetterImageInfo> getLetters(Integer psn) {
        List<LetterImageInfo> lettersList=new LinkedList<>();
        TORAProfile toraProfile=toraRepository.getTORAProfile();
        List<ComparableImageData> comparableImageDataList = toraRepository.getUploadResponse(psn).getListOfLetters();
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            LetterImageInfo letterImageInfo = new LetterImageInfo();
            letterImageInfo.setImage(comparableImageData.getImage());
            letterImageInfo.setUuid(comparableImageData.getUuid());
            letterImageInfo.setToraCharacterType(comparableImageData.getRepresentCharacter());
            LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(toraProfile.getNosachType(), comparableImageData.getPsn(), comparableImageData.getItemIdxInPage());
            letterImageInfo.setLetterPlaceResponse(letterPlaceResponse);
            lettersList.add(letterImageInfo);
        }
        return lettersList;
    }
}
