package com.tora.backend.image.nn;

import amten.ml.NNParams;
import amten.ml.NeuralNetwork;
import amten.ml.matrix.Matrix;
import amten.ml.matrix.MatrixUtils;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.PostTrainRequest;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.SerializationUtils;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_WIDTH;

/**
 * Created by SEGEVM on 7/10/2019.
 */
@Component
public class NNToraCharacterClassification {

    private float crossValidationPercent = 30; //TEMP for tests
    private int numOfColls=COMPARABLE_IMAGE_HEIGHT * COMPARABLE_IMAGE_WIDTH+1;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    public PostTrainRequest train(TrainRequest trainRequest, Matrix trainMatrix) throws Exception {
        logger.info("Build Matrix...");

        //Matrix trainMatrix=NNClassifyHelper.buildMatrix(comparableImageDataList, toraItemList, trainRequest.getSpecificLetters(), true,ImageAreasEnum.ALL);
        logger.info("Split Matrix...");
        Matrix[] split = MatrixUtils.split(trainMatrix, crossValidationPercent, 0);
        Matrix dataTrain = split[0];
        Matrix dataCV = split[1];

        // First column contains the classification label. The rest are the indata.
        Matrix xTrain = dataTrain.getColumns(2, -1);
        Matrix yTrain = dataTrain.getColumns(1, 1);


        Matrix xCV = dataCV.getColumns(2, -1);
        Matrix yCV = dataCV.getColumns(1, 1);
        Matrix pageCV = dataCV.getColumns(0, 0);

        NNParams params = new NNParams();
        boolean useConvolution = false;
        params.numClasses = getNumOfClasses(yTrain); // 27 letters
        params.hiddenLayerParams = useConvolution ? new NNParams.NNLayerParams[]{new NNParams.NNLayerParams(50, 5, 5, 2, 2), new NNParams.NNLayerParams(100, 5, 5, 2, 2)} :
                new NNParams.NNLayerParams[]{new NNParams.NNLayerParams(100)};
        params.maxIterations = useConvolution ? 10 : 200;
        params.learningRate = useConvolution ? 1E-2 : 0;
        NeuralNetwork nn = new NeuralNetwork(params);

        long startTime = System.currentTimeMillis();

        nn.train(xTrain,yTrain);

        System.out.println("Done. \nTraining time: " + String.format("%.3g", (System.currentTimeMillis() - startTime) / 1000.0) + "s");

        Map<ToraCharacterType,Integer> countLettersMap=new HashMap<>();
        int[] predictedClasses = nn.getPredictedClasses(xTrain);
        int correct = 0;

        for (int i = 0; i < predictedClasses.length; i++) {
            if (predictedClasses[i] == yTrain.get(i, 0)) {
                correct++;
            }
            ToraCharacterType toraCharacterType=ToraCharacterType.forindexNumber((int)yTrain.get(i,0));
            if (countLettersMap.get(toraCharacterType)==null) {
                countLettersMap.put(toraCharacterType,1);
            } else {
                int c=countLettersMap.get(toraCharacterType)+1;
                countLettersMap.put(toraCharacterType,c);
            }
        }
        System.out.println("Training set accuracy: " + String.format("%.5g", (double) correct/predictedClasses.length*100) + "%");

        predictedClasses = nn.getPredictedClasses(xCV);
        correct = 0;
        Map<Integer,Integer> mapOfGoodsPerPage=new HashMap<>();
        Map<Integer,Integer> mapOfBadsPerPage=new HashMap<>();

        for (int i = 0; i < predictedClasses.length; i++) {
            int pageNum=(int)pageCV.get(i,0);
            if (predictedClasses[i] == yCV.get(i, 0)) {
                correct++;
                Integer prevGoods=mapOfGoodsPerPage.get(pageNum);
                if (prevGoods==null) {
                    mapOfGoodsPerPage.put(pageNum,1);
                } else {
                    mapOfGoodsPerPage.put(pageNum,prevGoods+1);
                }
            } else {

                System.out.println("Classify:"+predictedClasses[i]+" Should be:"+yCV.get(i, 0));
                Integer prevBads=mapOfBadsPerPage.get(pageNum);
                if (prevBads==null) {
                    mapOfBadsPerPage.put(pageNum,1);
                } else {
                    mapOfBadsPerPage.put(pageNum,prevBads+1);
                }
            }
        }
        Map<Integer,Double> mapPagesCoressValidation=new HashMap<>();
        for (Integer pageNum : mapOfGoodsPerPage.keySet()) {
            int bad=mapOfBadsPerPage.get(pageNum)!=null?mapOfBadsPerPage.get(pageNum):0;
            int good=mapOfGoodsPerPage.get(pageNum);
            double cvr=(double)good/(bad+good)*100;
            mapPagesCoressValidation.put(pageNum,cvr);
        }

        double crossValidationResult=(double) correct/predictedClasses.length*100;
        System.out.println("Crossvalidation set accuracy: " + String.format("%.5g", crossValidationResult) + "%");
        PostTrainRequest postTrainRequest=new PostTrainRequest(crossValidationResult,
                trainRequest.getNeuralNetworkEnum(),
                SerializationUtils.serialize(nn),
                trainRequest.getSpecificLetters(),
                mapPagesCoressValidation,
                trainRequest.getPart(),
                trainRequest.getNumOfRequests(),
                CommonMethods.getMachineName());
        return postTrainRequest;
    }


    private int getNumOfClasses(Matrix yMatrix) {
        Set<Integer> classesSet=new HashSet<>();
        for (int i=0;i<yMatrix.numRows();i++) {
            classesSet.add((int)yMatrix.get(i,0));
        }
        return classesSet.size();
    }

}
