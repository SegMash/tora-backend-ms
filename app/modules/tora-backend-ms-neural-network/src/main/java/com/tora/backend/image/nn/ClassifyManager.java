package com.tora.backend.image.nn;

import amten.ml.NeuralNetwork;
import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ClassifyProcessingRequest;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.enums.ResponseLetterReasonEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.core.ToraRepositoryConfiguration;
import org.apache.tomcat.util.codec.binary.Base64;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.util.*;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.NOT_IN_LINE_FACTOR;
import static com.tora.backend.image.nn.NNClassifyHelper.getFirstThreePredictedClasses;

/**
 * Created by SEGEVM on 11/9/2019.
 */
@Service
public class ClassifyManager {
    private static final int MAX_CHECK_FORWARD_FACTOR=6; //5 לא מספיק טוב בגלל "בוא תבואתה
    private static final int MIN_CHECK_FORWARD_FACTOR=3;
    private static final int CHECK_FORWARD_STEPS=4; //support up to 3 missing or extra letters
    private static final float CHECK_FORWARD_CORRECT_PERCENT=0.9f;
    private final float DEFAULT_IGNORE_ON_CORRECT_CHANCE=0.1f;
    private final float MAX_LETTER_RESPONSES=100;
    private final float DEFAULT_IGNORE_ON_CORRECT_HE_QUF_CHANCE=0.1f;
    private final float MIN_VALUE_FOR_TRUST_LETTER=0.8f;
    private final ToraRepository toraRepository;
    private final ToraDataManager toraDataManager;
    private final UserProfileHolder userProfileHolder;
    private final List<ToraCharacterType> DO_NOT_CHECK_Y_OFFSET=Arrays.asList(
            ToraCharacterType.DALET,
            ToraCharacterType.VAV,
            ToraCharacterType.HET,
            ToraCharacterType.YOD,
            ToraCharacterType.FINAL_KAF,
            ToraCharacterType.LAMED,
            ToraCharacterType.RESH,
            ToraCharacterType.TAV);

    @Autowired
    public ClassifyManager(final ToraRepositoryConfiguration toraRepositoryConfiguration, final ToraDataManager toraDataManager, final UserProfileHolder userProfileHolder) {
        //System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        this.toraRepository=toraRepositoryConfiguration.getToraRepository();
        this.toraDataManager=toraDataManager;
        this.userProfileHolder=userProfileHolder;
    }

    public List<LetterResponse> classify(ClassifyProcessingRequest classifyProcessingRequest, List<ToraCharacter> toraItemList) throws Exception {
        int psn=classifyProcessingRequest.getPsn();
        ImageHolder imageHolder=null;
        if (classifyProcessingRequest.getImageBytes()!=null) {
            imageHolder = new ImageHolder(CommonMethods.getBufferedImage(classifyProcessingRequest.getImageBytes()));
        } else {
            imageHolder = toraRepository.getImageHolder(psn);
        }
        List<ComparableImageData> comparableImageDataList=null;
        if (!CommonMethods.isEmpty(classifyProcessingRequest.getComparableImageDataList())) {
            comparableImageDataList = classifyProcessingRequest.getComparableImageDataList();
        } else {
            comparableImageDataList = toraRepository.getUploadResponse(psn,null).getListOfLetters();
        }
        LetterResponseHelper letterResponseHelper = new LetterResponseHelper(userProfileHolder.getUserProfile().getNosachType(), imageHolder, psn, comparableImageDataList);
        Matrix classifyMatrix = NNClassifyHelper.buildMatrix(comparableImageDataList, toraItemList, null, false);

        // First column contains the classification label. The rest are the indata.
        Matrix xCV = classifyMatrix.getColumns(2, -1);
        Matrix yCV = classifyMatrix.getColumns(1, 1);

        Map<String,NeuralNetwork> nnMap = toraRepository.getNeuralNetworks(NeuralNetworkEnum.TORA_LETTERS, classifyProcessingRequest.getPart());
        return classify(letterResponseHelper,nnMap,xCV,yCV,comparableImageDataList,true);
    }

    private List<LetterResponse> classify(LetterResponseHelper letterResponseHelper, Map<String,NeuralNetwork> nnMap, Matrix xCV, Matrix yCV, List<ComparableImageData> comparableImageDataList, boolean stepInto) throws Exception {
        NeuralNetwork nn=nnMap.get(CommonMethods.EMPTY_STRING);
        float IGNORE_ON_CORRECT_CHANCE=DEFAULT_IGNORE_ON_CORRECT_CHANCE;
        float IGNORE_ON_CORRECT_HE_QUF_CHANCE=DEFAULT_IGNORE_ON_CORRECT_HE_QUF_CHANCE;
        if (userProfileHolder.getUserProfile().getMinCorrectChance()>0) {
            IGNORE_ON_CORRECT_CHANCE=userProfileHolder.getUserProfile().getMinCorrectChance();
            IGNORE_ON_CORRECT_HE_QUF_CHANCE=userProfileHolder.getUserProfile().getMinCorrectChance();
        }
        //TODO in case nn is null throw applicative exception
        List<LetterResponse> letterResponses = new LinkedList<>();
        Map<Integer,Integer> mapLineToIndexStartLetterInPage=new HashMap<>();
        Map<Integer,Integer> mapLineToIndexEndLetterInPage=new HashMap<>();
        double[][] predictedClasses = getFirstThreePredictedClasses(nn, xCV);
        int correct = 0;
        int indent=0;
        int numOfCheckedLetters=0;
        ComparableImageData prevComparableImageData=null;
        int lineNum=-1;
        int prevIndex=-1;
        for (int i = 0; i < predictedClasses.length && i+indent<yCV.numRows(); i++) {
            //System.out.println("i="+i);
            if (letterResponses.size()>MAX_LETTER_RESPONSES) {
                break;
            }
            ComparableImageData currentComparableImageData=comparableImageDataList.get(i);
            int shouldBeLetter=(int) yCV.get(i+indent, 0);
            if (shouldBeLetter==-1) {
                break;
            }
            if (stepInto && currentComparableImageData.getLineNum()!=lineNum) { //מציין תחילת שורה
                if (prevIndex>-1) {
                    mapLineToIndexEndLetterInPage.put(lineNum,prevIndex);
                }
                lineNum=currentComparableImageData.getLineNum();
                mapLineToIndexStartLetterInPage.put(lineNum,i+indent);
            }
            prevIndex=i+indent;
            numOfCheckedLetters++;
            double maxValue = -1.0D;
            int maxCol = 0;
            for (int c = 0; c < 27; c++) {
                if (predictedClasses[i][c] > maxValue) {
                    maxValue = predictedClasses[i][c];
                    maxCol = c;
                }
            }
            double correctChance=predictedClasses[i][shouldBeLetter];
            ResponseLetterReasonEnum attachedLetterEnum=checkForAttachedLetters(currentComparableImageData);
            if (!(ToraCharacterType.HE.getLetterIndex()==shouldBeLetter) && !(ToraCharacterType.QOF.getLetterIndex()==shouldBeLetter)) {
                if (maxCol != shouldBeLetter) {
                    //בדיקת נכונות עם הזזת האות למעלה ולמטה ולצדדים
                    //אותיות מסויימות שיש להן אותיות דומות לא יכולות להכלל בבדיקה הבאה. למשל ד-ר או ח-ת
                    boolean check=true;
                    if (check || !DO_NOT_CHECK_Y_OFFSET.contains(ToraCharacterType.forindexNumber(shouldBeLetter))) {
                        int checkOffsetHeight = 1;//(int) (COMPARABLE_IMAGE_HEIGHT * NOT_IN_LINE_FACTOR);
                        int checkOffsetWidth = 1;//(int) (COMPARABLE_IMAGE_WIDTH * 0.05f);
                        double maxCorrectChance = Integer.MIN_VALUE;
                        int maxCorrectOffset = 0;
                        int maxOffsetCheckCol = -1;
                        double maxCorrectOnShouldBeColChance = 0;
                        int yOffsetForCorrect = 0;
                        int xOffsetForCorrect = 0;
                        for (int xOffset = -1 * checkOffsetWidth; xOffset <= checkOffsetWidth; xOffset++) {
                            for (int yOffset = -1 * checkOffsetHeight; yOffset <= checkOffsetHeight; yOffset++) {
                                Matrix newHeightMatrix = NNClassifyHelper.buildMatrix(Arrays.asList(currentComparableImageData), null,null, false, xOffset, yOffset);
                                Matrix newHeightXCV = newHeightMatrix.getColumns(2, -1);
                                double[][] newHeightPredictedClasses = getFirstThreePredictedClasses(nn, newHeightXCV);
                                if (maxCorrectOnShouldBeColChance < newHeightPredictedClasses[0][shouldBeLetter]) {
                                    maxCorrectOnShouldBeColChance = newHeightPredictedClasses[0][shouldBeLetter];
                                    yOffsetForCorrect = yOffset;
                                    xOffsetForCorrect = xOffset;
                                }
                                for (int c = 0; c < 27; c++) {
                                    if (maxCorrectChance < newHeightPredictedClasses[0][c]) {
                                        maxCorrectChance = newHeightPredictedClasses[0][c];
                                        maxCorrectOffset = yOffset;
                                        maxOffsetCheckCol = c;
                                    }
                                }
                            }
                        }
                        /*if (maxOffsetCheckCol==shouldBeLetter) {הקוד הזה כוכב מפני שיכול להיות אות מוחלפת שבהזזה היא כן תראה כמו האות הנכונה
                            if (Math.abs(maxCorrectOffset)>=0) {
                                letterResponses.add(letterResponseHelper.createLetterResponse(maxOffsetCheckCol, shouldBeLetter, maxCorrectChance, currentComparableImageData, i, indent, ResponseLetterReasonEnum.CORRUPTED_LETTER.toString(), 1, !stepInto));
                            }
                            continue;
                        }*/
                        if (maxCorrectOnShouldBeColChance > correctChance) {
                            correctChance = maxCorrectOnShouldBeColChance;
                            //TODO - after all we need to drop a letter response if the offset is "NOT_IN_LINE" use the param: maxCorrectOnShouldBeOffset
                        }
                        if (correctChance > MIN_VALUE_FOR_TRUST_LETTER) {
                            if (attachedLetterEnum!=null) {
                                String respText=attachedLetterEnum.toString();
                                ComparableImageData respComparableImageData = currentComparableImageData;
                                if (attachedLetterEnum==ResponseLetterReasonEnum.LETTER_COVER_LETTER) {
                                    LetterIndication letterIndication=getLetterIndicationForAttachedLetters(currentComparableImageData);
                                    respText=ResponseLetterReasonEnum.CUT_LETTER.toString() + "(" + letterIndication.getMinDistanceOfLetters() + ")";
                                    respComparableImageData=letterIndication.getComparableImageDataList().get(0);
                                    i+=(letterIndication.getLetters().length-1);
                                    indent-=(letterIndication.getLetters().length-1);
                                }
                                letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, respComparableImageData, i, indent, respText, 1, !stepInto));
                            }
                            continue;
                        }
                    }
                    //בדיקה עם רשתות נוספות יותר ממוקדות
                    //getNeuralNetworkByLetter(xCV,i,nnMap,shouldBeLetter,maxCol);
                    //בדיקה לאות חתוכה
                    if (!CommonMethods.isEmpty(currentComparableImageData.getLetterIndications())) {
                        LetterIndicationAnswer letterIndicationAnswer=matchLetterIndications(nn,currentComparableImageData.getLetterIndications(),maxCol, correctChance,shouldBeLetter,IGNORE_ON_CORRECT_CHANCE);
                        if (letterIndicationAnswer!=null && letterIndicationAnswer.correctChance>MIN_VALUE_FOR_TRUST_LETTER && correctChance<letterIndicationAnswer.correctChance) { //וודאות לאות חתוכה
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, letterIndicationAnswer.correctChance, letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0), i, indent, ResponseLetterReasonEnum.CUT_LETTER.toString() + "(" + letterIndicationAnswer.letterIndication.getMinDistanceOfLetters() + ")",1,!stepInto));
                            i += (letterIndicationAnswer.letterIndication.getLetters().length - 1);
                            indent -= (letterIndicationAnswer.letterIndication.getLetters().length - 1);
                            prevComparableImageData = letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0);
                            continue;
                        }
                    }
                    //בדיקת האות עם הזזת הטקסט קדימה ואחורה
                    int step=0;
                    if (stepInto) {
                        for (int currentStep : getListOfSteps(CHECK_FORWARD_STEPS, stepInto)) {
                            Matrix subXCV;
                            Matrix subYCV;
                            List<ComparableImageData> subList;
                            if (currentStep>0) { //בודקים אם אותיות מיותרות
                                if (i + currentStep>= xCV.numRows()) {
                                    break;
                                }
                                subYCV = getSubMatrix(yCV, i + indent, MAX_CHECK_FORWARD_FACTOR);
                                subXCV = getSubMatrix(xCV, i + currentStep, MAX_CHECK_FORWARD_FACTOR);
                                subList = getSubComparableImageDataList(comparableImageDataList,i + currentStep, i + currentStep + MAX_CHECK_FORWARD_FACTOR);
                                /* int heQufFollowDaletResh=isHeQufFollowDaletResh(subYCV,currentStep);
                                if (heQufFollowDaletResh>-1) {
                                    subYCV = getSubMatrix(yCV, i + indent+1, MAX_CHECK_FORWARD_FACTOR);
                                    subXCV = getSubMatrix(xCV, i + currentStep+2, MAX_CHECK_FORWARD_FACTOR);
                                    subList = getSubComparableImageDataList(comparableImageDataList,i + currentStep+2, i + currentStep + 2 + MAX_CHECK_FORWARD_FACTOR);
                                }*/
                            } else { //בודקים אם חסרים אותיות
                                subXCV = getSubMatrix(xCV, i , MAX_CHECK_FORWARD_FACTOR);
                                subYCV = getSubMatrix(yCV, i + indent-currentStep, MAX_CHECK_FORWARD_FACTOR);
                                //תיקון עבור סרק בסוף עמוד
                                if (subYCV.numRows()<=MIN_CHECK_FORWARD_FACTOR+1 || subYCV.get(MIN_CHECK_FORWARD_FACTOR+1,0)==-1) {
                                    continue;
                                }
                                subList = getSubComparableImageDataList(comparableImageDataList,i, i + MAX_CHECK_FORWARD_FACTOR);
                            }
                            if (subXCV!=null && subXCV.numRows()>0 && subYCV.numRows()>=MIN_CHECK_FORWARD_FACTOR && subYCV.get(0,0)!=-1) { // && subXCV.numRows()>=MIN_CHECK_FORWARD_FACTOR) {
                                List<LetterResponse> checkLetterResponses = classify(letterResponseHelper, nnMap, subXCV, subYCV, subList, false);
                                if (CommonMethods.isEmpty(checkLetterResponses)) {
                                    step = currentStep;
                                    break;
                                }
                            }
                        }
                    }
                    if (step==0) {
                        if (attachedLetterEnum!=null) {
                            String respText=attachedLetterEnum.toString();
                            ComparableImageData respComparableImageData = currentComparableImageData;
                            if (attachedLetterEnum==ResponseLetterReasonEnum.LETTER_COVER_LETTER) {
                                LetterIndication letterIndication=getLetterIndicationForAttachedLetters(currentComparableImageData);
                                respText=ResponseLetterReasonEnum.CUT_LETTER.toString() + "(" + letterIndication.getMinDistanceOfLetters() + ")";
                                respComparableImageData=letterIndication.getComparableImageDataList().get(0);
                                i+=letterIndication.getLetters().length;
                                indent-=letterIndication.getLetters().length;
                            }
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, respComparableImageData, i, indent, respText, 1, !stepInto));
                        }
                        LetterIndication letterIndicationMaxNum=getLerrerIndicationMaxNum(currentComparableImageData, true);
                        if (letterIndicationMaxNum!=null) {
                            List<LetterIndicationAnswer> letterIndicationAnswers=softMatchLetterIndications(nn,currentComparableImageData.getLetterIndications(),shouldBeLetter);
                            LetterIndicationAnswer heOrQofAnswer=null;
                            for (LetterIndicationAnswer letterIndicationAnswer : letterIndicationAnswers) {
                                //זוהתה ה או ק
                                if (letterIndicationAnswer.maxCol==ToraCharacterType.HE.getLetterIndex() || letterIndicationAnswer.maxCol==ToraCharacterType.QOF.getLetterIndex()) {
                                    heOrQofAnswer=letterIndicationAnswer;
                                    break;
                                }
                            }
                            if (heOrQofAnswer!=null) {
                                letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, heOrQofAnswer.correctChance, heOrQofAnswer.letterIndication.getComparableImageDataList().get(0), i, indent, ResponseLetterReasonEnum.WRONG_LETTER.toString(),1,!stepInto));
                                i += (heOrQofAnswer.letterIndication.getLetters().length - 1);
                                indent -= (heOrQofAnswer.letterIndication.getLetters().length - 1);
                                continue;
                            }
                        }
                        if (correctChance<IGNORE_ON_CORRECT_CHANCE) {
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i, indent, ResponseLetterReasonEnum.WRONG_LETTER.toString(),1,!stepInto));
                        }
                        prevComparableImageData=currentComparableImageData;
                        continue;
                    }
                    String letterResponseText;
                    if (step>0) { //אות או יותר מיותר
                        indent-=step;
                        letterResponseText=String.format(ResponseLetterReasonEnum.EXTRA_LETTERS.toString(),(step));
                        if (step==1) {
                            letterResponseText=ResponseLetterReasonEnum.EXTRA_LETTER.toString();
                        }
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,0,comparableImageDataList.get(i),i, (indent+step),letterResponseText,1,!stepInto));
                    } else { //אות או יותרת חסרות
                        letterResponseText=String.format(ResponseLetterReasonEnum.MISSING_LETTERS.toString(),(Math.abs(step)));
                        if (step==-1) {
                            letterResponseText=ResponseLetterReasonEnum.MISSING_LETTER.toString();
                        }
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,0,comparableImageDataList.get(i),i, indent,letterResponseText,Math.abs(step),!stepInto));
                        indent-=step;
                        i--; //במקרה של אות חסרה אני רוצה לבדוק שוב את אותה האות הפעם בהזחה המתאימה
                    }

                    prevComparableImageData=comparableImageDataList.get(i);
                    continue;
                    //}
                } else {
                    if (!CommonMethods.isEmpty(currentComparableImageData.getLetterIndications())) { //בדיקה לאות חתוכה במקרה שגם החלק החתוך מזוהה כמו שצריך
                        LetterIndicationAnswer letterIndicationAnswer = matchLetterIndications(nn, currentComparableImageData.getLetterIndications(), maxCol, correctChance, shouldBeLetter,IGNORE_ON_CORRECT_CHANCE);
                        if (letterIndicationAnswer!=null
                                && letterIndicationAnswer.correctChance>IGNORE_ON_CORRECT_CHANCE
                                //&& letterIndicationAnswer.correctChance>correctChance
                                && letterIndicationAnswer.letterIndication.getCommonPercent()>0.67f) {//TODO need to check also gap between 2 parts. if the gap is small it's a CUT LETTER otherwise it's a COVER LETER
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, letterIndicationAnswer.correctChance, letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0), i, indent, ResponseLetterReasonEnum.CUT_LETTER.toString()+"("+letterIndicationAnswer.letterIndication.getMinDistanceOfLetters()+")",1,!stepInto));
                            i+=(letterIndicationAnswer.letterIndication.getLetters().length-1);
                            indent-=(letterIndicationAnswer.letterIndication.getLetters().length-1);
                            prevComparableImageData=letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0);
                            continue;
                        }
                    }
                    if (correctChance>IGNORE_ON_CORRECT_CHANCE) {
                       if (attachedLetterEnum!=null) {
                           letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i, indent, attachedLetterEnum.toString(),1,!stepInto));
                       }
                       correct++;
                       prevComparableImageData=currentComparableImageData;
                       continue; //אות נכונה ממשיכים הלאה
                    } else {
                        //אות משובשת! זוהתה האות אך לא נמצאה אות בסבירות יותר גבוהה מהמינימום
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i, indent, ResponseLetterReasonEnum.CORRUPTED_LETTER.toString(),1,!stepInto));
                    }
                }
            } else { //אמור להיות כאן ה או ק
                if (i+1>=xCV.numRows() && !stepInto) {
                    break;
                }
                /* Change 1 */
                LetterIndication letterIndicationMaxNum=getLerrerIndicationMaxNum(currentComparableImageData, true);
                if (letterIndicationMaxNum!=null) { //אם אכן האות הנבדקת היא ה/ק אזי חייב להיות ערך כאן
                    List<LetterIndicationAnswer> letterIndicationAnswers=softMatchLetterIndications(nn,currentComparableImageData.getLetterIndications(),shouldBeLetter);
                    LetterIndicationAnswer mostCloseAnswer=null;
                    LetterIndicationAnswer correctAnswer=null;
                    for (LetterIndicationAnswer letterIndicationAnswer : letterIndicationAnswers) {
                        if (letterIndicationAnswer.correctChance>IGNORE_ON_CORRECT_HE_QUF_CHANCE) {
                            correctAnswer=letterIndicationAnswer;
                            break;
                        } else {
                            //כאן יש לבדוק אם הזזת האות למעלה ולמטה תתן תוצאה טובה יותר
                            int checkOffsetHeight=4;
                            int checkOffsetWidth=1;
                            double maxCorrectChance=Integer.MIN_VALUE;
                            int maxCorrectOffset=0;
                            int maxOffsetCheckCol=-1;
                            double maxCorrectOnShouldBeColChance=0;
                            int maxCorrectOnShouldBeOffset=0;
                            for (int xOffset = -1 * checkOffsetWidth; xOffset <= checkOffsetWidth; xOffset++) {
                                for (int yOffset = -1 * checkOffsetHeight; yOffset <= checkOffsetHeight; yOffset++) {
                                    Matrix newHeightMatrix = NNClassifyHelper.buildMatrix(Arrays.asList(letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0)), null,null, false, xOffset, yOffset);
                                    Matrix newHeightXCV = newHeightMatrix.getColumns(2, -1);
                                    double[][] newHeightPredictedClasses = getFirstThreePredictedClasses(nn, newHeightXCV);
                                    if (maxCorrectOnShouldBeColChance < newHeightPredictedClasses[0][shouldBeLetter]) {
                                        maxCorrectOnShouldBeColChance = newHeightPredictedClasses[0][shouldBeLetter];
                                        maxCorrectOnShouldBeOffset = yOffset;
                                    }
                                    for (int c = 0; c < 27; c++) {
                                        if (maxCorrectChance < newHeightPredictedClasses[0][c]) {
                                            maxCorrectChance = newHeightPredictedClasses[0][c];
                                            maxCorrectOffset = yOffset;
                                            maxOffsetCheckCol = c;
                                        }
                                    }
                                }
                            }
                            if (maxOffsetCheckCol==shouldBeLetter) {
                                correctAnswer=letterIndicationAnswer;
                                if (Math.abs(maxCorrectOffset)>=NOT_IN_LINE_FACTOR*COMPARABLE_IMAGE_HEIGHT) {
                                    letterResponses.add(letterResponseHelper.createLetterResponse(maxOffsetCheckCol, shouldBeLetter, maxCorrectChance, letterIndicationAnswer.letterIndication.getComparableImageDataList().get(0), i, indent, ResponseLetterReasonEnum.NOT_INLINE_LETTER.toString() + "(" + maxCorrectOnShouldBeOffset + ")", 1, !stepInto));
                                }
                                break;
                            }
                            if (maxCorrectOnShouldBeColChance>IGNORE_ON_CORRECT_HE_QUF_CHANCE) {
                                correctAnswer=letterIndicationAnswer;
                                if (Math.abs(maxCorrectOnShouldBeOffset)>=NOT_IN_LINE_FACTOR*COMPARABLE_IMAGE_HEIGHT) {
                                    letterResponses.add(letterResponseHelper.createLetterResponse(maxOffsetCheckCol, shouldBeLetter, maxCorrectChance, currentComparableImageData, i, indent, ResponseLetterReasonEnum.NOT_INLINE_LETTER.toString() + "(" + maxCorrectOffset + ")", 1, !stepInto));
                                }
                                break;
                            }
                            if (mostCloseAnswer==null || mostCloseAnswer.correctChance<letterIndicationAnswer.correctChance) {
                                mostCloseAnswer=letterIndicationAnswer;
                            }
                        }
                    }
                    if (correctAnswer!=null) {
                        if (attachedLetterEnum!=null) {
                            if (attachedLetterEnum==ResponseLetterReasonEnum.DOWN_ATTACHED_LETTERS
                                    || attachedLetterEnum==ResponseLetterReasonEnum.UP_ATTACHED_LETTERS) {

                                letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i, indent, attachedLetterEnum.toString(), 1, !stepInto));
                            }
                        }
                        i += (correctAnswer.letterIndication.getLetters().length - 1);
                        indent -= (correctAnswer.letterIndication.getLetters().length - 1);
                        continue;
                    }
                    //אם הגענו לכאן סימן שלא זוהתה ה או ק אבל האות כן מפוצלת
                    letterResponses.add(letterResponseHelper.createLetterResponse(mostCloseAnswer.maxCol, shouldBeLetter, correctChance, mostCloseAnswer.letterIndication.getComparableImageDataList().get(0), i, indent,ResponseLetterReasonEnum.WRONG_LETTER.toString() ,1,!stepInto));
                    i += (mostCloseAnswer.letterIndication.getLetters().length - 1);
                    indent -= (mostCloseAnswer.letterIndication.getLetters().length - 1);
                    continue;
                } else { //זוהתה אות לא מפוצלת!!!



                /*if (i+1<xCV.numRows() && isHeOrQufIdentified(predictedClasses[i],maxCol,predictedClasses[i+1],shouldBeLetter)) {
                    int numOfExtraPieces=getLerrerIndicationHeQofPieces(currentComparableImageData)-1;
                    if (numOfExtraPieces>1) {
                        letterIndicationMaxNum=getLerrerIndicationMaxNum(currentComparableImageData, true);
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, predictedClasses[i+1][shouldBeLetter], letterIndicationMaxNum.getComparableImageDataList().get(0), i, indent, ResponseLetterReasonEnum.CUT_LETTER.toString()+"("+letterIndicationMaxNum.getMinDistanceOfLetters()+")",1,!stepInto));
                        prevComparableImageData=letterIndicationMaxNum.getComparableImageDataList().get(0);
                    } else {
                        prevComparableImageData=currentComparableImageData;
                    }

                    if (attachedLetterEnum!=null) {
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i, indent, attachedLetterEnum.toString(),1,!stepInto));
                    }
                    i+=numOfExtraPieces;
                    indent-=numOfExtraPieces;
                    correct++;

                    continue;
                } else {
                    //TODO - איך ייתכן שלא זוהתה האות. ייתכן שצריך לאמן את האותיות ה/ק גם בשלמותן
                    //או שמדובר באות אחת שגויה או בה/ק שלא זוהו
                    if (i+1<xCV.numRows()
                            && !CommonMethods.isEmpty(currentComparableImageData.getLetterIndications()) //כנראה שמדובר בה/ק
                            && currentComparableImageData.getLetterIndications().get(0).getCommonPercent()>0.34f) { //don't increase this value
                        i++;
                        indent--;
                        currentComparableImageData=currentComparableImageData.getLetterIndications().get(0).getComparableImageDataList().get(0);
                    }*/
                    //אפשרות נוספת אות חסרה או מיותרת!
                    int step=0;
                    if (stepInto) {
                        for (int currentStep : getListOfSteps(CHECK_FORWARD_STEPS, stepInto)) {
                            Matrix subXCV;
                            Matrix subYCV;
                            List<ComparableImageData> subList;
                            if (currentStep>0) { //בודקים אם אותיות מיותרות
                                if (i + currentStep>= xCV.numRows()) {
                                    break;
                                }
                                subXCV = getSubMatrix(xCV, i + currentStep, MAX_CHECK_FORWARD_FACTOR);
                                subYCV = getSubMatrix(yCV, i + indent, MAX_CHECK_FORWARD_FACTOR);
                                subList = getSubComparableImageDataList(comparableImageDataList,i + currentStep, i + currentStep + MAX_CHECK_FORWARD_FACTOR);
                            } else { //בודקים אם חסרים אותיות
                                subXCV = getSubMatrix(xCV, i , MAX_CHECK_FORWARD_FACTOR);
                                subYCV = getSubMatrix(yCV, i + indent-currentStep, MAX_CHECK_FORWARD_FACTOR);
                                subList = getSubComparableImageDataList(comparableImageDataList,i, i + MAX_CHECK_FORWARD_FACTOR);
                            }
                            List<LetterResponse> checkLetterResponses = classify(letterResponseHelper, nnMap, subXCV, subYCV, subList, false);
                            if (subXCV!=null && subXCV.numRows()>0 && subYCV.numRows()>=MIN_CHECK_FORWARD_FACTOR && subXCV.numRows()>=MIN_CHECK_FORWARD_FACTOR) {
                                if (CommonMethods.isEmpty(checkLetterResponses)) {
                                    step = currentStep;
                                    break;
                                }
                            }
                        }
                    }
                    if (step==0) {
                        if (correctChance<IGNORE_ON_CORRECT_CHANCE) {
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, i-1, indent, ResponseLetterReasonEnum.WRONG_LETTER.toString(),1,!stepInto));
                        }
                        prevComparableImageData=currentComparableImageData;
                        continue;
                    }
                    String letterResponseText;
                    if (step>0) { //אות או יותר מיותר
                        indent-=step;
                        letterResponseText=String.format(ResponseLetterReasonEnum.EXTRA_LETTERS.toString(),(step));
                        if (step==1) {
                            letterResponseText=ResponseLetterReasonEnum.EXTRA_LETTER.toString();
                        }
                    } else { //אות או יותרת חסרות
                        indent-=step;
                        letterResponseText=String.format(ResponseLetterReasonEnum.MISSING_LETTERS.toString(),(Math.abs(step)));
                        if (step==-1) {
                            letterResponseText=ResponseLetterReasonEnum.MISSING_LETTER.toString();
                        }
                    }
                    letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,0,currentComparableImageData,i, (indent+step),letterResponseText,1,!stepInto));
                    prevComparableImageData=currentComparableImageData;
                    continue;
                }
            }
            //System.out.println("****** Process: "+i+" Of "+xCV.numRows()+" letters.******");
        }
        //System.out.println("****** Correct: "+correct+" Of "+numOfCheckedLetters+" letters.******");

        if (stepInto) { //אם אנחנו לא בתוך רקורסיה
            mapLineToIndexEndLetterInPage.put(lineNum,prevIndex);
            //לתרגם פסוקים לטקסט שורה בלבד
            //Plan: for each letterResponse - find its line #
            for (LetterResponse letterResponse : letterResponses) {
                int line=letterResponse.getLineNum();
                int startIdx=mapLineToIndexStartLetterInPage.get(line);
                int endIdx=mapLineToIndexEndLetterInPage.get(line);
                letterResponseHelper.updateResponseLetterText(letterResponse,startIdx,endIdx);
            }
            ImageMetadata imageMetadata=toraRepository.getImageMetadata(comparableImageDataList.get(0).getPsn());
            imageMetadata.getPageData().setFirstLineSize(mapLineToIndexEndLetterInPage.get(1));
            toraRepository.saveImageMetadata(imageMetadata);
            //find begin index of line X, find end index of line Y
            //Get text between X & Y

        }
        return letterResponses;
    }














    private ResponseLetterReasonEnum checkForAttachedLetters(ComparableImageData comparableImageData) {
        if (CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
            return null;
        }
        for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
            if (letterIndication.getReasonEnum()==ResponseLetterReasonEnum.DOWN_ATTACHED_LETTERS
                    || letterIndication.getReasonEnum()==ResponseLetterReasonEnum.UP_ATTACHED_LETTERS
                    || letterIndication.getReasonEnum()==ResponseLetterReasonEnum.LETTER_COVER_LETTER && letterIndication.getCommonPercent()==1) {
                return letterIndication.getReasonEnum();
            }
        }
        return null;
    }

    private LetterIndication getLetterIndicationForAttachedLetters(ComparableImageData comparableImageData) {
        if (CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
            return null;
        }
        for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
            if (letterIndication.getReasonEnum()==ResponseLetterReasonEnum.DOWN_ATTACHED_LETTERS
                    || letterIndication.getReasonEnum()==ResponseLetterReasonEnum.UP_ATTACHED_LETTERS
                    || letterIndication.getReasonEnum()==ResponseLetterReasonEnum.LETTER_COVER_LETTER && letterIndication.getCommonPercent()==1) {
                return letterIndication;
            }
        }
        return null;
    }


    private List<LetterIndicationAnswer> softMatchLetterIndications(NeuralNetwork nn, List<LetterIndication> letterIndicationList, int shouldBeLetter) throws Exception {
        double secondaryCorrectChance=0;
        int maxSecondaryCol=-1;
        List<LetterIndicationAnswer> listAnswer=new ArrayList<>();
        for (LetterIndication letterIndication : letterIndicationList) {
            if (!CommonMethods.isEmpty(letterIndication.getComparableImageDataList())) {
                Matrix secondaryClassifyMatrix = NNClassifyHelper.buildMatrix(letterIndication.getComparableImageDataList(), null,null, false);
                Matrix secondaryXCV = secondaryClassifyMatrix.getColumns(2, -1);
                double[][] secondaryPredictedClasses = getFirstThreePredictedClasses(nn, secondaryXCV);
                double max=Math.max(secondaryPredictedClasses[0][ToraCharacterType.HE.getLetterIndex()],secondaryPredictedClasses[0][ToraCharacterType.QOF.getLetterIndex()]);
                secondaryCorrectChance=secondaryPredictedClasses[0][shouldBeLetter];
                double secondaryMaxValue=Integer.MIN_VALUE;
                for (int c = 0; c < 27; c++) {
                    if (secondaryPredictedClasses[0][c] > secondaryMaxValue) {
                        secondaryMaxValue = secondaryPredictedClasses[0][c];
                        maxSecondaryCol = c;
                    }
                }
                listAnswer.add(new LetterIndicationAnswer(letterIndication,secondaryCorrectChance,maxSecondaryCol));
            }
        }
        return listAnswer;
    }

    private LetterIndicationAnswer matchLetterIndications(NeuralNetwork nn, List<LetterIndication> letterIndicationList, int maxCol, double correctChance, int shouldBeLetter, float IGNORE_ON_CORRECT_CHANCE) throws Exception {
        int secondaryMaxCol=0;
        int bestSecondaryMaxCol=0;
        double maxLetterIndicationValue=correctChance;
        LetterIndication bestLetterIndication=null;
        boolean otherLetterFound=false;
        for (LetterIndication letterIndication : letterIndicationList) {
            if (!CommonMethods.isEmpty(letterIndication.getComparableImageDataList())) {
                Matrix secondaryClassifyMatrix = NNClassifyHelper.buildMatrix(letterIndication.getComparableImageDataList(), null,null, false);
                Matrix secondaryXCV = secondaryClassifyMatrix.getColumns(2, -1);
                double[][] secondaryPredictedClasses = getFirstThreePredictedClasses(nn, secondaryXCV);
                double secondaryMaxValue = -1.0D;
                secondaryMaxCol = 0;
                for (int c = 0; c < 27; c++) {
                    if (secondaryPredictedClasses[0][c] > secondaryMaxValue) {
                        secondaryMaxValue = secondaryPredictedClasses[0][c];
                        secondaryMaxCol = c;
                    }
                }
                if ((correctChance < secondaryPredictedClasses[0][shouldBeLetter] ||  secondaryPredictedClasses[0][shouldBeLetter] > MIN_VALUE_FOR_TRUST_LETTER)
                        && secondaryPredictedClasses[0][shouldBeLetter]>IGNORE_ON_CORRECT_CHANCE) { //נמצאה אינדיקציה מתאימה בסבירות גבוהה
                    maxLetterIndicationValue = secondaryMaxValue;
                    bestSecondaryMaxCol = secondaryMaxCol;
                    bestLetterIndication = letterIndication;
                    correctChance=secondaryPredictedClasses[0][shouldBeLetter];
                } else if (bestSecondaryMaxCol!=0 && secondaryMaxValue > MIN_VALUE_FOR_TRUST_LETTER && secondaryMaxValue > correctChance && secondaryMaxCol!=shouldBeLetter && maxCol!=shouldBeLetter) { //זזהתה אות אחרת אבל בוודאות שזו האות. יש להחזיר טעות באות
                    bestLetterIndication = letterIndication;
                    otherLetterFound=true;
                }
            }
        }
        if (bestLetterIndication!=null) {
            if (bestSecondaryMaxCol == shouldBeLetter) { //אות אחת - בהכרח מדובר באות חתוכה ולא 2 אותיות
                return new LetterIndicationAnswer(bestLetterIndication,correctChance,secondaryMaxCol);
            }
        }
        return null;
    }

    @Deprecated
    private boolean isHeOrQufIdentified(double[] predictedClasses, int maxCol, double[] nextPredictedClasses, int shouldBeLetter) {
        return false;
    }

    private double getChanceToBeHeOrQuf(double[] predictedClasses,double[] nextPredictedClasses) {
        double firstLetterChance1=Math.max(predictedClasses[ToraCharacterType.DALET.getLetterIndex()],predictedClasses[ToraCharacterType.RESH.getLetterIndex()]);
        double firstLetterChance2=Math.max(predictedClasses[ToraCharacterType.LAMED.getLetterIndex()],predictedClasses[ToraCharacterType.VAV.getLetterIndex()]);
        double firstLetterChance=Math.max(firstLetterChance1,firstLetterChance2);
        double secondLetter=Math.max(nextPredictedClasses[ToraCharacterType.HE.getLetterIndex()],nextPredictedClasses[ToraCharacterType.QOF.getLetterIndex()]);
        return (firstLetterChance * secondLetter);
    }


    class LetterResponseHelper {
        private int psn;
        private ImageHolder imageHolder;
        private NosachType nosachType;
        private List<ComparableImageData> comparableImageDataList;
        private LetterResponseHelper(NosachType nosachType, ImageHolder imageHolder, int psn, List<ComparableImageData> comparableImageDataList) {
            this.psn=psn;
            this.nosachType=nosachType;
            this.imageHolder=imageHolder;
            this.comparableImageDataList=comparableImageDataList;
        }
        private LetterResponse createLetterResponse(int classifiedCol, int shouldBeCol, double correctChange, ComparableImageData comparableImageData, int xIndex, int yIndent, String letterReasonText, int countLetters, boolean dummyMode) throws Exception {
            if (dummyMode) {
                return new LetterResponse.LetterResponseBuilder().build();
            }
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(comparableImageData.getImage(), "png", bos);
            String comparableImageString = new String(Base64.encodeBase64(bos.toByteArray()));
            PageData pageData=toraRepository.getImageMetadata(psn).getPageData();
            LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(nosachType, pageData, xIndex+yIndent);
            //LetterPlaceResponse letterPlaceResponse = getLetterPlaceResponse(toraProfile, psn, comparableImageDataList, xIndex, yIndent);
            letterPlaceResponse.setCountLetters(countLetters);
            LetterResponse letterResponse = new LetterResponse.LetterResponseBuilder()
                    .classified(ToraCharacterType.forindexNumber(classifiedCol))
                    .trained(ToraCharacterType.forindexNumber(shouldBeCol))
                    .correctChance(correctChange)
                    .psn(psn)
                    .lineNum(comparableImageData.getLineNum())
                    .imageUUID(comparableImageData.getUuid())
                    .letterPlaceResponse(letterPlaceResponse)
                    .responseLetterReasonText(letterReasonText)
                    .letterIndications(null) //כרגע לא צריך
                    .letterImage(comparableImageData.getImageBytes())
                    .letterIndex(xIndex)
                    .wordImage(CommonMethods.getImageBytes(NNClassifyHelper.getGridWordImage(comparableImageData, imageHolder, userProfileHolder.getUserProfile().getAverageOfLetterWidth())))
                    .build();
            return letterResponse;
        }

        public void updateResponseLetterText(LetterResponse letterResponse, int idxStart, int idxEnd) {
            PageData pageData=toraRepository.getImageMetadata(psn).getPageData();
            String newText=toraDataManager.getSectionText(nosachType,pageData,idxStart,idxEnd);
            letterResponse.getLetterPlaceResponse().setText(newText);
            letterResponse.getLetterPlaceResponse().setLetterIdxInPasuk(letterResponse.getLetterPlaceResponse().getLetterIdxInPage()-idxStart+1);
        }
    }

    private void getNeuralNetworkByLetter(Matrix xCV, int index, Map<String,NeuralNetwork> nnMap, int shouldBeLetter, int maxCol) throws Exception {
        ToraCharacterType shouldBeLtterType=ToraCharacterType.forindexNumber(shouldBeLetter);
        ToraCharacterType maxColType=ToraCharacterType.forindexNumber(maxCol);

        List<NeuralNetwork> neuralNetworkList=new ArrayList<>();
        for (String key : nnMap.keySet()) {
            if (key.contains(shouldBeLtterType.toString()) && key.contains(maxColType.toString())) {
                neuralNetworkList.add(nnMap.get(key));
            }
        }
        Matrix letterMatrix=xCV.getRows(index,index);
        for (NeuralNetwork nn : neuralNetworkList) {
            double[][] predictedClasses = getFirstThreePredictedClasses(nn, xCV);
        }
    }

    private LetterIndication getLerrerIndicationMaxNum(ComparableImageData comparableImageData, boolean onlyCutLetter) {
        int maxIndications=1;
        LetterIndication letterIndicationWithMaxNum=null;
        if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
            for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                if (maxIndications<letterIndication.getLetters().length &&
                        (letterIndication.getCommonPercent()>0.24f || !onlyCutLetter)) { //TODO - this is not good for cut letters with 3 parts and also wrong letter
                    maxIndications=letterIndication.getLetters().length;
                    letterIndicationWithMaxNum=letterIndication;
                }
            }
        }
        return letterIndicationWithMaxNum;
    }

    private int getLerrerIndicationPieces(ComparableImageData comparableImageData) {
        int maxIndications=2;
        if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
            for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                if (maxIndications<letterIndication.getLetters().length &&
                        (letterIndication.getCommonPercent()>0.8f)) {
                    maxIndications=letterIndication.getLetters().length;
                }
            }
        }
        return maxIndications;
    }

    private List<Integer> getListOfSteps(int size, boolean stepInto) {
        List<Integer> listOfSteps=new ArrayList<>();
        //listOfSteps.add(0);
        if (!stepInto) {
            return listOfSteps;
        }
        for (int i=1;i<=size;i++) {
            listOfSteps.add(i);
            listOfSteps.add(i*-1);
        }
        return listOfSteps;
    }

    private Matrix getSubMatrix(Matrix mat, int start, int maxNumOfRows) {
        if (start>mat.numRows()-1) {
            return null;
        }
        if (mat.numRows()<start+maxNumOfRows) {
            maxNumOfRows=mat.numRows()-start;
        }
        return mat.getRows(start,start+maxNumOfRows-1);
    }

    private List<ComparableImageData> getSubComparableImageDataList(List<ComparableImageData> comparableImageDataList, int startIndex, int toIndex ) {
        if (startIndex>comparableImageDataList.size()-1) {
            return null;
        }
        if (toIndex>comparableImageDataList.size()) {
            toIndex=comparableImageDataList.size();
        }
        return comparableImageDataList.subList(startIndex,toIndex);
    }

    private int isHeQufFollowDaletResh(Matrix yCV, int step) {
        if (step>0) {
            for (int row = 0; row < yCV.numRows()-step; row++) {
                if (yCV.get(row, 0) == ToraCharacterType.DALET.getLetterIndex() || yCV.get(row, 0) == ToraCharacterType.RESH.getLetterIndex()) {
                    if (yCV.get(row + step,0)==ToraCharacterType.HE.getLetterIndex() || yCV.get(row + step,0)==ToraCharacterType.QOF.getLetterIndex()) {
                        return row;
                    }
                }
            }
        }
        return -1;
    }

    class LetterIndicationAnswer {
        LetterIndication letterIndication;
        double correctChance;
        int maxCol;

        public LetterIndicationAnswer(LetterIndication letterIndication, double correctChance,int maxCol) {
            this.letterIndication = letterIndication;
            this.correctChance = correctChance;
            this.maxCol=maxCol;
        }
    }


}
