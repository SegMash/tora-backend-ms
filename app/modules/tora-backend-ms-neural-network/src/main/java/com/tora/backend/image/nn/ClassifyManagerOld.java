package com.tora.backend.image.nn;

import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.TORAProfile;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.repositories.api.ToraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 11/9/2019.
 */
@Service
public class ClassifyManagerOld {
    private static final int CHECK_FORWARD_FACTOR=30;
    private static final int CHECK_FORWARD_STEPS=4; //support up to 3 missing or extra letters
    private static final float CHECK_FORWARD_CORRECT_PERCENT=0.9f;
    private final float IGNORE_ON_CORRECT_CHANCE=0.01f;
    private final float MAX_VALUE_FOR_TRUST_LETTER=0.99f;
    private final ToraRepository toraRepository;
    private final ToraDataManager toraDataManager;
    private final UserProfileHolder userProfileHolder;

    @Autowired
    public ClassifyManagerOld(final ToraRepository toraRepository, final ToraDataManager toraDataManager, final UserProfileHolder userProfileHolder) {
        this.toraRepository=toraRepository;
        this.toraDataManager=toraDataManager;
        this.userProfileHolder=userProfileHolder;
    }

    public List<LetterResponse> classify(TORAProfile toraProfile, int psn, BufferedImage image, List<ComparableImageData> comparableImageDataList) throws Exception {
        /*LetterResponseHelper letterResponseHelper=new LetterResponseHelper(image,psn,toraProfile);*/

        List<LetterResponse> letterResponses=new LinkedList<>();
/*
        Matrix classifyMatrix=NNClassifyHelper.buildMatrix(comparableImageDataList, false);

        // First column contains the classification label. The rest are the indata.
        Matrix xCV = classifyMatrix.getColumns(1, -1);
        Matrix yCV = classifyMatrix.getColumns(0, 0);

        NeuralNetwork nn = toraRepository.getNeuralNetwork(NeuralNetworkEnum.TORA_LETTERS);
        int[] maxChanceResult=nn.getPredictedClasses(xCV);
        double[][] predictedClasses = getFirstThreePredictedClasses(nn, xCV);
        int correct = 0;
        int indent=0;
        for (int i = 0; i < predictedClasses.length ; i++) {
            //System.out.println("i="+i);
            ComparableImageData currentComparableImageData=comparableImageDataList.get(i);
            int shouldBeLetter=(int) yCV.get(i+indent, 0);
            double maxValue = -1.0D;
            int maxCol = 0;
            for (int c = 0; c < 27; c++) {
                if (predictedClasses[i][c] > maxValue) {
                    maxValue = predictedClasses[i][c];
                    maxCol = c;
                }
            }
            double correctChance=predictedClasses[i][shouldBeLetter];
            if (maxCol == shouldBeLetter && CommonMethods.isEmpty(currentComparableImageData.getLetterIndications())) {
                continue; //אות נכונה ממשיכים הלאה
            }
            */
/*if (maxValue > MAX_VALUE_FOR_TRUST_LETTER && CommonMethods.isEmpty(currentComparableImageData.getLetterIndications())) {
                letterResponses.add(letterResponseHelper.createLetterResponse(maxCol, shouldBeLetter, correctChance, currentComparableImageData, (i + indent), ResponseLetterReasonEnum.WRONG_LETTER.toString()));
                continue;
            }*//*

            //הסיכוי שזה כן האות הנכונה

            boolean isAttachedLetter=false;
            ResponseLetterReasonEnum attachedEnum=null;
            if (!CommonMethods.isEmpty(currentComparableImageData.getLetterIndications())) {
                double maxLetterIndicationValue=predictedClasses[i][shouldBeLetter];
                LetterIndication bestLetterIndication=null;
                boolean otherLetterFound=false;
                int secondaryMaxCol=0;
                int bestSecondaryMaxCol=0;
                for (LetterIndication letterIndication : currentComparableImageData.getLetterIndications()) {
                    if (letterIndication.getReasonEnum()==ResponseLetterReasonEnum.DOWN_ATTACHED_LETTERS || letterIndication.getReasonEnum()==ResponseLetterReasonEnum.UP_ATTACHED_LETTERS) {
                        isAttachedLetter=true;
                        attachedEnum=letterIndication.getReasonEnum();
                    }
                    if (!CommonMethods.isEmpty(letterIndication.getComparableImageDataList())) {
                        Matrix secondaryClassifyMatrix = NNClassifyHelper.buildMatrix(letterIndication.getComparableImageDataList(), false);
                        Matrix secondaryXCV = secondaryClassifyMatrix.getColumns(1, -1);
                        double[][] secondaryPredictedClasses = getFirstThreePredictedClasses(nn, secondaryXCV);
                        double secondaryMaxValue = -1.0D;
                        secondaryMaxCol = 0;
                        for (int c = 0; c < 27; c++) {
                            if (secondaryPredictedClasses[0][c] > secondaryMaxValue) {
                                secondaryMaxValue = secondaryPredictedClasses[0][c];
                                secondaryMaxCol = c;
                            }
                        }
                        if (correctChance < secondaryPredictedClasses[0][shouldBeLetter] && secondaryPredictedClasses[0][shouldBeLetter]>IGNORE_ON_CORRECT_CHANCE) { //נמצאה אינדיקציה מתאימה בסבירות גבוהה
                            maxLetterIndicationValue = secondaryMaxValue;
                            bestSecondaryMaxCol = secondaryMaxCol;
                            bestLetterIndication = letterIndication;
                            correctChance=secondaryPredictedClasses[0][shouldBeLetter];
                        } else if (bestSecondaryMaxCol!=0 && secondaryMaxValue > MAX_VALUE_FOR_TRUST_LETTER && secondaryMaxValue > correctChance && secondaryMaxCol!=shouldBeLetter && maxCol!=shouldBeLetter) { //זזהתה אות אחרת אבל בוודאות שזו האות. יש להחזיר טעות באות
                            bestLetterIndication = letterIndication;
                            otherLetterFound=true;
                        }
                    }
                }
                if (bestLetterIndication!=null) {
                    currentComparableImageData=bestLetterIndication.getComparableImageDataList().get(0);
                    if (bestSecondaryMaxCol == shouldBeLetter) { //אות אחת - בהכרח מדובר באות חתוכה ולא 2 אותיות
                        if (!((shouldBeLetter==ToraCharacterType.HE.getLetterIndex() || shouldBeLetter==ToraCharacterType.QOF.getLetterIndex()) && bestLetterIndication.getLetters().length==2)) {
                            letterResponses.add(letterResponseHelper.createLetterResponse(bestSecondaryMaxCol, shouldBeLetter, maxLetterIndicationValue, bestLetterIndication.getComparableImageDataList().get(0), i, (i + indent), ResponseLetterReasonEnum.CUT_LETTER.toString()));
                        }
                        i+=bestLetterIndication.getLetters().length-1; //לדלג אותיות חתוכות קדימה
                        indent-=(bestLetterIndication.getLetters().length-1);
                        continue; //אות נכונה. מסיטים את i ממשיכים הלאה
                    } else {
                        if (otherLetterFound && maxCol != shouldBeLetter) {
                            //במקרה של אות חתוכה זה נכון. במקרה של 2 אותיות צמודות זה לא נכון
                            if (bestLetterIndication.getCommonPercent()>=0.24) {
                                letterResponses.add(letterResponseHelper.createLetterResponse(secondaryMaxCol, shouldBeLetter, maxLetterIndicationValue, bestLetterIndication.getComparableImageDataList().get(0), i, (i + indent), ResponseLetterReasonEnum.WRONG_LETTER.toString()));
                                i+=bestLetterIndication.getLetters().length-1; //לדלג אותיות חתוכות קדימה
                                indent-=(bestLetterIndication.getLetters().length-1);
                                continue;
                            }
                        }
                        maxValue=maxLetterIndicationValue; //שומרים את הערך יכול להיות שבנוסף יש גם אות מיותרת או חסרה
                    }
                } else {
                    if (maxCol == shouldBeLetter) { //האות בחתיכה אחת יותר נכון מאשר חתיכות נוספות במקרה הזה האות לא מפוצלת ולכן תקין
                        if (isAttachedLetter) {
                            letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,correctChance,currentComparableImageData,i, (i+indent),attachedEnum.toString()));
                        }
                        continue;
                    }
                }
            }

            boolean foundCorrect=false;
            int step=0;
            for (int currentStep : getListOfSteps(CHECK_FORWARD_STEPS)) {
                int nextCorrect = 0;
                int incorrect=0;
                int nextI = i;
                int nextJ = i;
                for (; incorrect+nextCorrect < CHECK_FORWARD_FACTOR && nextJ+indent+currentStep < yCV.numRows() && (nextJ + indent + currentStep) > 0; nextI++) {
                    if (nextJ+indent+currentStep >= yCV.numRows() || nextI>=predictedClasses.length) {
                        break;
                    }
                    while ((yCV.get(nextJ + indent + currentStep, 0)==ToraCharacterType.HE.getLetterIndex() || yCV.get(nextJ + indent + currentStep, 0)==ToraCharacterType.QOF.getLetterIndex())
                        && nextJ+indent+currentStep < yCV.numRows() && nextI<predictedClasses.length){
                        nextI+=(getLerrerIndicationMaxNum(comparableImageDataList.get(nextI),true));
                        nextJ++;
                    }
                    if (nextJ+indent+currentStep >= yCV.numRows() || nextI>=predictedClasses.length) {
                        break;
                    }
                    if (getLerrerIndicationMaxNum(comparableImageDataList.get(nextI),true)>1) {
                        nextI++;
                    }
                    if (nextI>=predictedClasses.length) {
                        break;
                    }
                    if (maxChanceResult[nextI] == yCV.get(nextJ + indent + currentStep, 0)) {
                        nextCorrect++;
                    } else {
                        incorrect++;
                    }
                    nextJ++;
                }
                float correctPercent = (float) nextCorrect / (float) (incorrect+nextCorrect);
                if (correctPercent>=CHECK_FORWARD_CORRECT_PERCENT) {
                    foundCorrect=true;
                    step=currentStep;
                    break;
                }
            }
            if (foundCorrect && step!=0) {
                String letterResponseText;
                if (step<0) { //אות או יותר מיותר
                    indent+=step;
                    letterResponseText=String.format(ResponseLetterReasonEnum.EXTRA_LETTERS.toString(),(step*-1));
                    if (step==-1) {
                        letterResponseText=ResponseLetterReasonEnum.EXTRA_LETTER.toString();
                    }
                } else { //אות או יותרת חסרות
                    indent+=step;
                    letterResponseText=String.format(ResponseLetterReasonEnum.MISSING_LETTERS.toString(),(step));
                    if (step==-1) {
                        letterResponseText=ResponseLetterReasonEnum.MISSING_LETTER.toString();
                    }
                }
                letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,0,currentComparableImageData,i, (i+indent),letterResponseText));
            } else { //אות שגוייה בדוק עד כמה והחזר במידת הצורך
                if (correctChance<IGNORE_ON_CORRECT_CHANCE) {
                    if (getLerrerIndicationMaxNum(comparableImageDataList.get(i),true)==1) { //במידה ומדובר באות אחת עם 2 חלקים צריך להציג את 2 החלקים. במידה ומדובר ב2 אותיות חופפות צריך להציג רק את הראשונה העיקרית
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,correctChance,comparableImageDataList.get(i), i, (i+indent),ResponseLetterReasonEnum.WRONG_LETTER.toString()));
                    } else {
                        letterResponses.add(letterResponseHelper.createLetterResponse(maxCol,shouldBeLetter,correctChance,currentComparableImageData,i, (i+indent),ResponseLetterReasonEnum.WRONG_LETTER.toString()));
                    }
                }
            }
            //אם האות המזוהה נכון מורכבת מ2 אותיות יש לקדם את האינדקס בעוד 1
            int letterParts=getLerrerIndicationMaxNum(comparableImageDataList.get(i),true);
            i+=letterParts-1;
            indent-=(letterParts-1);
        }
*/
        return letterResponses;
    }


/*
    private double[][] getFirstThreePredictedClasses(NeuralNetwork nn, Matrix x) throws Exception {
        Matrix y = nn.getPredictions(x);
        double[][] predictedClasses = new double[x.numRows()][27];


        for(int row = 0; row < y.numRows(); ++row) {
            for(int col = 0; col < y.numColumns(); ++col) {
                predictedClasses[row][col] = y.get(row, col);
            }
        }
        return predictedClasses;
    }
*/

/*
    class LetterResponseHelper {
        private int psn;
        private BufferedImage image;
        private TORAProfile toraProfile;
        private LetterResponseHelper(BufferedImage image, int psn, TORAProfile toraProfile) {
            this.psn=psn;
            this.image=image;
            this.toraProfile=toraProfile;
        }
        private LetterResponse createLetterResponse(int classifiedCol, int shouldBeCol, double correctChange, ComparableImageData comparableImageData, int xIndex, int yIndex, String letterReasonText) throws Exception {

            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(comparableImageData.getImage(), "png", bos);
            String comparableImageString = new String(Base64.encodeBase64(bos.toByteArray()));
            LetterPlaceResponse letterPlaceResponse = toraDataManager.getLetterPlaceResponse(toraProfile.getNosachType(), psn, yIndex);
            LetterResponse letterResponse = new LetterResponse.LetterResponseBuilder()
                    .classified(ToraCharacterType.forindexNumber(classifiedCol))
                    .trained(ToraCharacterType.forindexNumber(shouldBeCol))
                    .correctChance(correctChange)
                    .psn(psn)
                    .imageUUID(comparableImageData.getUuid())
                    .encodedLetter(comparableImageString)
                    .encodedGridWord(NNClassifyHelper.getGridWordImageAsString(comparableImageData, image))
                    .letterPlaceResponse(letterPlaceResponse)
                    .responseLetterReasonText(letterReasonText)
                    .letterIndications(null) //כרגע לא צריך
                    .letterImage(comparableImageData.getImage())
                    .letterIndex(xIndex)
                    .build();
            return letterResponse;
        }
    }
*/

/*
    private int getLerrerIndicationMaxNum(ComparableImageData comparableImageData, boolean onlyCutLetter) {
        int maxIndications=1;
        if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
            for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                if (maxIndications<letterIndication.getLetters().length &&
                        (letterIndication.getCommonPercent()>0.24f || !onlyCutLetter)) { //TODO - this is not good for cut letters with 3 parts and also wrong letter
                    maxIndications=letterIndication.getLetters().length;
                }
            }
        }
        return maxIndications;
    }

    private List<Integer> getListOfSteps(int size) {
        List<Integer> listOfSteps=new ArrayList<>();
        listOfSteps.add(0);
        for (int i=1;i<=size;i++) {
            listOfSteps.add(i);
            listOfSteps.add(i*-1);
        }
        return listOfSteps;
    }

    public List<LetterResponse> classifyHeQuf(TORAProfile toraProfile, int psn, BufferedImage image, List<ComparableImageData> comparableImageDataList) throws Exception {
        List<LetterResponse> letterResponses=new LinkedList<>();
        Matrix classifyMatrix=NNClassifyHelper.buildMatrix(comparableImageDataList, false);
        Matrix xCV = classifyMatrix.getColumns(1, -1);
        Matrix yCV = classifyMatrix.getColumns(0, 0);
        NeuralNetwork nn = toraRepository.getNeuralNetwork(NeuralNetworkEnum.HE_QUF);
        int[] maxChanceResult=nn.getPredictedClasses(xCV);
        for (int i = 0; i < maxChanceResult.length-1 ; i++) {
            if (!CommonMethods.isEmpty(comparableImageDataList.get(i).getLetterIndications())) {
                if (maxChanceResult[i]==NNClassifyHelper.HE_QUF_BIG_PART
                        &&
                        maxChanceResult[i+1]==NNClassifyHelper.HE_QUF_SMALL_PART) {
                    comparableImageDataList.get(i).getLetterIndications().get(0).getSecondaryGrid().printGrid();
                }
            }
        }
        return letterResponses;
    }
*/

}
