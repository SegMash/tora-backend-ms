package com.tora.backend.repositories.core.sql;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.db.dao.ComparableDataDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Created by SEGEVM on 12/15/2019.
 */

@Service("sql")
public class ToraRepositorySqlImpl implements ToraRepository {
    private final ComparableDataDao comparableDataDao;

    @Autowired
    public ToraRepositorySqlImpl(final ComparableDataDao comparableDataDao) {
        this.comparableDataDao=comparableDataDao;
    }

    @Override
    public void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn, Set<ToraCharacterType> filterLetters) {
        comparableDataDao.deleteNeuralNetwork(neuralNetworkEnum,filterLetters);
        comparableDataDao.insertNeuralNetwork(neuralNetworkEnum,nn,filterLetters);
    }

    @Override
    public Map<String,NeuralNetwork> getNeuralNetworks(NeuralNetworkEnum neuralNetworkEnum) {
        return comparableDataDao.getNeuralNetworks(neuralNetworkEnum);
    }

    @Override
    public void saveUploadResponse(UploadResponse uploadResponse, int psn) {
        comparableDataDao.deletePsnData(psn);
        for (ComparableImageData comparableImageData : uploadResponse.getListOfLetters()) {
            comparableDataDao.insertComparableData(CommonMethods.getEmptyString(),comparableImageData);
        }
    }

    @Override
    public UploadResponse getUploadResponse(int psn, Set<ToraCharacterType> filterLetters) {
        //TODO - populate numOfExpectedLetter & threshold (should be saved in different table (pageMetaData)
        UploadResponse uploadResponse=new UploadResponse(psn,
                comparableDataDao.getComparableImageDataList(psn,CommonMethods.getEmptyString(),filterLetters),
                0,
                0);
        return uploadResponse;
    }

    @Override
    public void saveClassifyResponse(int psn, ClassifyResponse classifyResponse) {
        comparableDataDao.deleteClassifyResponse(psn);
        comparableDataDao.insertClassifyResponse(classifyResponse);
    }

    @Override
    public ClassifyResponse getClassifyResponse(int psn) {
        return comparableDataDao.getClassifyResponse(psn);
    }

    @Override
    public void saveTrainResult(TrainResults trainResults) {
        //comparableDataDao.deleteTrainResult();
        comparableDataDao.insertTrainResult(trainResults);
    }

    @Override
    public TrainResults getTrainResults() {
        return comparableDataDao.getTrainResult();
    }

    @Override
    public void saveStatusUpdateRequest(StatusUpdateRequest statusUpdateRequest) {
        comparableDataDao.insertStatusUpdateRequest(statusUpdateRequest);
    }

    @Override
    public List<StatusUpdateRequest> getUpdateRequestList() {
        return comparableDataDao.getStatusUpdateRequests();
    }

    @Override
    public void saveImageHolder(int psn, ImageHolder imageHolder) {
        comparableDataDao.deleteImageHolder(psn);
        comparableDataDao.insertImageHolder(psn,imageHolder);
    }

    @Override
    public ImageHolder getImageHolder(int psn) {
        return comparableDataDao.getImageHolder(psn);
    }

    @Override
    public ImageMetadata getImageMetadata(int psn) {
        return comparableDataDao.getImageMetadata(psn);
    }
}
