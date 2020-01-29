package com.tora.backend.image.nn;

import amten.ml.NNParams;
import amten.ml.NeuralNetwork;
import amten.ml.matrix.Matrix;
import amten.ml.matrix.MatrixUtils;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.ToraItem;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.core.ToraRepositoryConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.*;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_WIDTH;

/**
 * Created by SEGEVM on 7/10/2019.
 */
@Component
public class NNToraCharacterClassification {

    private float crossValidationPercent = 30; //TEMP for tests
    private int numOfColls=COMPARABLE_IMAGE_HEIGHT * COMPARABLE_IMAGE_WIDTH+1;
    private final ToraRepository toraRepository;

    private final Logger logger = LoggerFactory.getLogger(getClass());
    @Autowired
    public NNToraCharacterClassification(final ToraRepositoryConfiguration toraRepositoryConfiguration) {
        this.toraRepository=toraRepositoryConfiguration.getToraRepository();
    }

    public TrainResults train(TrainRequest trainRequest, List<ComparableImageData> comparableImageDataList, List<ToraItem> toraItemList) throws Exception {
        logger.info("Build Matrix...");
        logger.info(OffsetDateTime.now().toString());

        Matrix trainMatrix=NNClassifyHelper.buildMatrix(comparableImageDataList, toraItemList, trainRequest.getSpecificLetters(), true,ImageAreasEnum.ALL);
        logger.info(OffsetDateTime.now().toString());
        logger.info("Split Matrix...");
        logger.info(OffsetDateTime.now().toString());
        Matrix[] split = MatrixUtils.split(trainMatrix, crossValidationPercent, 0);
        Matrix dataTrain = split[0];
        Matrix dataCV = split[1];

        // First column contains the classification label. The rest are the indata.
        Matrix xTrain = dataTrain.getColumns(2, -1);
        Matrix yTrain = dataTrain.getColumns(1, 1);
        //List<Matrix> matrixXList=new LinkedList<>();
        //List<Matrix> matrixYList=new LinkedList<>();
        //MatrixUtils.split(xTrain,yTrain,1000,matrixXList,matrixYList);



        Matrix xCV = dataCV.getColumns(2, -1);
        Matrix yCV = dataCV.getColumns(1, 1);
        Matrix pageCV = dataCV.getColumns(0, 0);

        NNParams params = new NNParams();
        boolean useConvolution = false;
        params.numClasses = getNumOfClasses(yTrain); // 27 letters
        params.hiddenLayerParams = useConvolution ? new NNParams.NNLayerParams[]{new NNParams.NNLayerParams(50, 5, 5, 2, 2), new NNParams.NNLayerParams(100, 5, 5, 2, 2)} :
                new NNParams.NNLayerParams[]{new NNParams.NNLayerParams(100)};
        params.maxIterations = useConvolution ? 10 : 300;
        params.learningRate = useConvolution ? 1E-2 : 0;
        NeuralNetwork nn = new NeuralNetwork(params);

        long startTime = System.currentTimeMillis();
        /*for (int i=0;i<matrixXList.size();i++) {
            nn.train(matrixXList.get(i), matrixYList.get(i));
        }*/
        logger.info("Start Training...");
        nn.train(xTrain,yTrain);
        logger.info("Done. Save NN...");
        toraRepository.saveNeuralNetwork(NeuralNetworkEnum.TORA_LETTERS, nn,trainRequest.getSpecificLetters());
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
        Set<Integer> setOfGoodPages=new HashSet<>();
        Set<Integer> setOfBadPages=new HashSet<>();

        for (int i = 0; i < predictedClasses.length; i++) {
            int pageNum=(int)pageCV.get(i,0);
            if (predictedClasses[i] == yCV.get(i, 0)) {
                correct++;
                setOfGoodPages.add(pageNum);
            } else {
                setOfBadPages.add(pageNum);
                System.out.println("Classify:"+predictedClasses[i]+" Should be:"+yCV.get(i, 0));
            }
        }
        double crossValidationResult=(double) correct/predictedClasses.length*100;
        System.out.println("Crossvalidation set accuracy: " + String.format("%.5g", crossValidationResult) + "%");
        TrainStatusEnum trainStatusEnum=crossValidationResult==100?TrainStatusEnum.TRAIN_SUCESS:TrainStatusEnum.TRAIN_FAILED;
        TrainResults trainResults=new TrainResults(setOfGoodPages,setOfBadPages,trainStatusEnum,null,crossValidationResult,countLettersMap);
        return trainResults;
    }


    private int getNumOfClasses(Matrix yMatrix) {
        Set<Integer> classesSet=new HashSet<>();
        for (int i=0;i<yMatrix.numRows();i++) {
            classesSet.add((int)yMatrix.get(i,0));
        }
        return classesSet.size();
    }
}
