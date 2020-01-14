package com.tora.backend.repositories.core.files;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.TORAProfile;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.security.api.SecurityManagerInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.util.*;

import static com.tora.backend.common.profiles.ImageProcessingConstants.DB_FILES_PATH;

/**
 * Created by SEGEVM on 7/17/2019.
 */
@Service("files")
public class ToraRepositoryFileImpl implements ToraRepository {
    Logger logger = LoggerFactory.getLogger(this.getClass());

    private final SecurityManagerInt securityManager;

    //private Map<String,List<ComparableImageData>> pagesCache=new HashMap<>();
    private Map<String,NeuralNetwork> nnCache=new LinkedHashMap<>();
    private Map<String,TORAProfile> profilesCache=new LinkedHashMap<>();
    //private Map<String,BufferedImage> imageCache=new LinkedHashMap<>();
    //private Map<String,UploadResponse> uploadResponseCache=new LinkedHashMap<>();

    @Autowired
    public ToraRepositoryFileImpl(final SecurityManagerInt securityManager) {
        this.securityManager=securityManager;
    }

    @Override
    public void saveTORAProfile(TORAProfile toraProfile) {
        String toraProfilePath=String.format("%s/%s/toraProfie.obj",DB_FILES_PATH,getTenant());
        checkDir(toraProfilePath);
        try {
            ObjectOutputStream objectOut = new ObjectOutputStream(new FileOutputStream(toraProfilePath));
            objectOut.writeObject(toraProfile);
            objectOut.close();
            logger.info("Save toraProfile successfully!");
            profilesCache.put(getTenant(),toraProfile);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public TORAProfile getTORAProfile() {
        if (profilesCache.containsKey(getTenant())) {
            return profilesCache.get(getTenant());
        }
        String toraProfilePath=String.format("%s/%s/toraProfie.obj",DB_FILES_PATH,getTenant());
        File file=new File(toraProfilePath);
        if (!file.exists()) {
            return null;
        }
        TORAProfile toraProfile=null;
        try {
            ObjectInputStream readObject=new ObjectInputStream(new FileInputStream(toraProfilePath));
            toraProfile=(TORAProfile)readObject.readObject();
            readObject.close();
            profilesCache.put(getTenant(),toraProfile);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            return toraProfile;
        }
    }

    @Override
    public void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn, Set<ToraCharacterType> filterLetters) {
        String nnPath=String.format("%s/%s/%s.obj",DB_FILES_PATH,getTenant(),neuralNetworkEnum.toString());
        checkDir(nnPath);
        try {
            ObjectOutputStream objectOut = new ObjectOutputStream(new FileOutputStream(nnPath));
            objectOut.writeObject(nn);
            objectOut.close();
            logger.info(String.format("Save Neural Network %s successfully!",neuralNetworkEnum.toString()));
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        nnCache.put(getTenant(),nn);
    }

    @Override
    public Map<String,NeuralNetwork> getNeuralNetworks(NeuralNetworkEnum neuralNetworkEnum) {
        Map<String,NeuralNetwork> neuralNetworkMap=new HashMap<>();
        if (nnCache.containsKey(getTenant())) {
            neuralNetworkMap.put(CommonMethods.EMPTY_STRING,nnCache.get(getTenant()));
            return neuralNetworkMap;
        }
        String nnPath=String.format("%s/%s/%s.obj",DB_FILES_PATH,getTenant(),neuralNetworkEnum.toString());
        File file=new File(nnPath);
        if (!file.exists()) {
            return null;
        }
        NeuralNetwork nn=null;
        try {
            ObjectInputStream readObject=new ObjectInputStream(new FileInputStream(nnPath));
            nn=(NeuralNetwork) readObject.readObject();
            readObject.close();
            nnCache.put(getTenant(),nn);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            neuralNetworkMap.put(CommonMethods.EMPTY_STRING,nn);
            return neuralNetworkMap;
        }
    }

    @Override
    public void saveUploadResponse(UploadResponse uploadResponse, int psn) {
        String filePrefix="upload";
        logger.info("Page "+psn+". Save page data. "+uploadResponse.getListOfLetters().size()+" Pieces were extracted from page.");
        String pagePath = String.format("%s/%s/%s_%d.obj", DB_FILES_PATH, getTenant(), filePrefix, psn );
        checkDir(pagePath);
        try {
            ObjectOutputStream objectOut = new ObjectOutputStream(new FileOutputStream(pagePath));
            objectOut.writeObject(uploadResponse);
            objectOut.close();
            logger.info("Save page " + psn + " successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }

    @Override
    public UploadResponse getUploadResponse(int psn, Set<ToraCharacterType> filterLetters) {
        String filePrefix="upload";
        String pagePath=String.format("%s/%s/%s_%d.obj",DB_FILES_PATH,getTenant(),filePrefix, psn);
        File file=new File(pagePath);
        if (!file.exists()) {
            logger.warn("Classify/Train "+psn+" Data Not Found. ");
            return null;
        }
        UploadResponse uploadResponse=null;

        try {
            ObjectInputStream readObject = new ObjectInputStream(new FileInputStream(file));
            uploadResponse=(UploadResponse) readObject.readObject();
            readObject.close();
            //uploadResponseCache.put(getCacheId(psn),uploadResponse);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            return uploadResponse;
        }
    }

    @Override
    public void saveClassifyResponse(int psn, ClassifyResponse classifyResponse) {
        String filePrefix="classify";
        logger.info("Page "+psn+". Save page data. "+classifyResponse.getLetterResponses().size()+" letters were classified wrong.");
        String pagePath = String.format("%s/%s/%s_%d.obj", DB_FILES_PATH, getTenant(), filePrefix, psn );
        checkDir(pagePath);
        try {
            ObjectOutputStream objectOut = new ObjectOutputStream(new FileOutputStream(pagePath));
            objectOut.writeObject(classifyResponse);
            objectOut.close();
            logger.info("Save classify " + psn + " successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }

    }

    @Override
    public ClassifyResponse getClassifyResponse(int psn) {
        String filePrefix="classify";
        String pagePath=String.format("%s/%s/%s_%d.obj",DB_FILES_PATH,getTenant(),filePrefix, psn);
        File file=new File(pagePath);
        if (!file.exists()) {
            logger.warn("Classify "+psn+" Data Not Found. ");
            return null;
        }
        ClassifyResponse classifyResponse=null;

        try {
            ObjectInputStream readObject = new ObjectInputStream(new FileInputStream(file));
            classifyResponse=(ClassifyResponse) readObject.readObject();
            readObject.close();
            //uploadResponseCache.put(getCacheId(psn),uploadResponse);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        } finally {
            return classifyResponse;
        }
    }

    @Override
    public void saveTrainResult(TrainResults trainResults) {
        throw new RuntimeException("NOT SUPPORTED");
    }

    @Override
    public TrainResults getTrainResults() {
        throw new RuntimeException("NOT SUPPORTED");
    }

    @Override
    public void saveStatusUpdateRequest(StatusUpdateRequest statusUpdateRequest) {
        throw new RuntimeException("NOT SUPPORTED");
    }

    @Override
    public List<StatusUpdateRequest> getUpdateRequestList() {
        throw new RuntimeException("NOT SUPPORTED");
    }


    public String getTenant() {
        if (securityManager==null) {
            return "segev3";
        }
        return securityManager.getUserName();
    }

    private void checkDir(String filePath) {
        File directory=new File(filePath).getParentFile();
        if (!directory.exists()) {
            if (!directory.getParentFile().exists()) {
                directory.getParentFile().mkdir();
            }
            directory.mkdir();
        }
    }

    private String getCacheId(int psn) {
        return String.format("%s_%d",getTenant(),psn);
    }
}
