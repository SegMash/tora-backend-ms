package com.tora.backend.repositories.core.sql;

import amten.ml.NeuralNetwork;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.TORAProfile;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.repositories.api.ToraRepository;
import com.tora.backend.repositories.db.dao.ComparableDataDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
    public void saveTORAProfile(TORAProfile toraProfile) {

    }

    @Override
    public TORAProfile getTORAProfile() {
        return null;
    }

    @Override
    public void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn) {
        comparableDataDao.deleteNeuralNetwork(neuralNetworkEnum);
        comparableDataDao.insertNeuralNetwork(neuralNetworkEnum,nn);
    }

    @Override
    public NeuralNetwork getNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum) {
        return comparableDataDao.getNeuralNetwork(neuralNetworkEnum);
    }

    @Override
    public void saveUploadResponse(UploadResponse uploadResponse, int psn) {
        comparableDataDao.deletePsnData(psn);
        for (ComparableImageData comparableImageData : uploadResponse.getListOfLetters()) {
            comparableDataDao.insertComparableData(CommonMethods.getEmptyString(),comparableImageData);
        }
    }

    @Override
    public UploadResponse getUploadResponse(int psn) {
        //TODO - populate numOfExpectedLetter & threshold (should be saved in different table (pageMetaData)
        UploadResponse uploadResponse=new UploadResponse(psn,
                comparableDataDao.getComparableImageDataList(psn,CommonMethods.getEmptyString()),
                0,
                0);
        return uploadResponse;
    }

    @Override
    public void saveClassifyResponse(int psn, ClassifyResponse classifyResponse) {
        comparableDataDao.deleteLetterResponses(psn);
        for (LetterResponse letterResponse : classifyResponse.getLetterResponses()) {
            comparableDataDao.insertLetterResponse(letterResponse);
        }
    }

    @Override
    public ClassifyResponse getClassifyResponse(int psn) {
        ClassifyResponse classifyResponse=new ClassifyResponse(psn);
        classifyResponse.setLetterResponses(comparableDataDao.getLetterResponses(psn));
        return classifyResponse;
    }
}
