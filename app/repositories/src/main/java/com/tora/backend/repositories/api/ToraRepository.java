package com.tora.backend.repositories.api;

import amten.ml.NeuralNetwork;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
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
    void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn, Set<ToraCharacterType> filterLetters);
    Map<String,NeuralNetwork> getNeuralNetworks (NeuralNetworkEnum neuralNetworkEnum);

    void saveUploadResponse(UploadResponse uploadResponse, int psn);
    UploadResponse getUploadResponse(int psn, Set<ToraCharacterType> filterLetters);

    void saveClassifyResponse(int psn, ClassifyResponse classifyResponse);
    ClassifyResponse getClassifyResponse(int psn);

    void saveTrainResult(TrainResults trainResults);
    TrainResults getTrainResults();

    void saveStatusUpdateRequest(StatusUpdateRequest statusUpdateRequest);
    List<StatusUpdateRequest> getUpdateRequestList();

    void saveImageHolder(int psn, ImageHolder imageHolder);
    ImageHolder getImageHolder(int psn);

    ImageMetadata getImageMetadata(int psn);
}