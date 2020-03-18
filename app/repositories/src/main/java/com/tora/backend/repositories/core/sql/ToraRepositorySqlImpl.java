package com.tora.backend.repositories.core.sql;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.*;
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
    public void saveNeuralNetwork(PostTrainRequest postTrainRequest) {
        //comparableDataDao.deleteNeuralNetwork(postTrainRequest);
        if (CommonMethods.isEmpty(comparableDataDao.getNeuralNetworks(postTrainRequest.getNeuralNetworkEnum(),postTrainRequest.getPart()))) {
            comparableDataDao.insertNeuralNetwork(postTrainRequest);
        } else {
            comparableDataDao.updateNeuralNetwork(postTrainRequest);
        }
    }

    @Override
    public Map<String,NeuralNetwork> getNeuralNetworks(NeuralNetworkEnum neuralNetworkEnum, int part) {
        return comparableDataDao.getNeuralNetworks(neuralNetworkEnum, part);
    }

    @Override
    public double getMaxResultOfNeuralNetworks(PostTrainRequest postTrainRequest) {
        return comparableDataDao.getMaxResultOfNeuralNetworks(postTrainRequest);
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
    public void saveTrainResults(TrainResults trainResults) {
        comparableDataDao.insertTrainResults(trainResults);
    }

    @Override
    public Map<String,TrainResults> getTrainResults() {
        return comparableDataDao.getTrainResults();
    }

    @Override
    public void saveTrainPageStatus(TrainPageStatus trainPageStatus) {
        comparableDataDao.insertTrainPageStatus(trainPageStatus);
    }

    @Override
    public List<TrainPageStatus> getTrainPageStatus() {
        return comparableDataDao.getTrainPagesStatus();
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

    @Override
    public int countMatrixTrainRequest() {
        return comparableDataDao.countMatrixTrainRequest();
    }

    @Override
    public List<byte[]> getAllMatrixTrainRequest() {
        return comparableDataDao.getAllMatrixTrainRequest();
    }

    @Override
    public void insertPreTrainMatrix(TrainRequest trainRequest) {
        comparableDataDao.insertPreTrainMatrix(trainRequest);
    }

    @Override
    public List<Integer> getBadPages() {
        return comparableDataDao.getBadPages();
    }

    @Override
    public void saveImageMetadata(ImageMetadata imageMetadata) {
        comparableDataDao.deleteMetadata(imageMetadata.getPsn());
        comparableDataDao.insertMetadata(imageMetadata);
    }
}
