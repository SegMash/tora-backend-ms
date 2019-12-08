package com.tora.backend.repositories.api;

import amten.ml.NeuralNetwork;
import com.tora.backend.domain.model.TORAProfile;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;

public interface ToraRepository {
    void saveTORAProfile(TORAProfile toraProfile);
    TORAProfile getTORAProfile();
    //void saveLetterImagesList(List<ComparableImageData> comparableImageDataList, int psn, boolean onlyCache);
    //List<ComparableImageData> getLetterImagesList(int psn);
    void saveImage(int psn, ImageHolder imageHolder, boolean onlyCache);
    ImageHolder getImage(int psn);
    void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn);
    NeuralNetwork getNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum);
    void saveUploadResponse(UploadResponse uploadResponse, int psn);
    UploadResponse getUploadResponse(int psn);
    void saveClassifyResponse(int psn, ClassifyResponse classifyResponse);
    ClassifyResponse getClassifyResponse(int psn);
}