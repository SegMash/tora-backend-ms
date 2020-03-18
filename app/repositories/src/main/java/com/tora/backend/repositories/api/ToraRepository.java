package com.tora.backend.repositories.api;

import amten.ml.NeuralNetwork;
import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface ToraRepository {
    void saveNeuralNetwork(PostTrainRequest postTrainRequest);
    Map<String,NeuralNetwork> getNeuralNetworks (NeuralNetworkEnum neuralNetworkEnum,int part);
    double getMaxResultOfNeuralNetworks(PostTrainRequest postTrainRequest);

    void saveUploadResponse(UploadResponse uploadResponse, int psn);
    UploadResponse getUploadResponse(int psn, Set<ToraCharacterType> filterLetters);

    void saveClassifyResponse(int psn, ClassifyResponse classifyResponse);
    ClassifyResponse getClassifyResponse(int psn);

    void saveTrainResults(TrainResults trainResults);
    Map<String,TrainResults> getTrainResults();

    void saveTrainPageStatus(TrainPageStatus trainPageStatus);
    List<TrainPageStatus> getTrainPageStatus();

    void saveStatusUpdateRequest(StatusUpdateRequest statusUpdateRequest);
    List<StatusUpdateRequest> getUpdateRequestList();

    void saveImageHolder(int psn, ImageHolder imageHolder);
    ImageHolder getImageHolder(int psn);

    ImageMetadata getImageMetadata(int psn);
    void saveImageMetadata(ImageMetadata imageMetadata);

    int countMatrixTrainRequest();
    List<byte[]> getAllMatrixTrainRequest();
    void insertPreTrainMatrix(TrainRequest trainRequest);

    List<Integer> getBadPages();
}