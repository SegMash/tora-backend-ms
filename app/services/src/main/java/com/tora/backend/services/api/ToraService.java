package com.tora.backend.services.api;

import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;

import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/16/2019.
 */
public interface ToraService {
    UploadResponse uploadImage(ImageProcessingRequest imageProcessingRequest);
    void trainPages(TrainRequest trainRequest);
    List<ClassifyResponse> getClassifyResults(List<Integer> psnList);
    void classifyPage(ClassifyProcessingRequest classifyProcessingRequest);
    List<LetterImageInfo> getLetters(Integer letterId, Integer letterCount, List<Integer> excludePages);
    Map<String,List<LetterImageInfo>> getLetters(Integer letterCount, List<Integer> excludePages, List<Integer> includePages);
    List<LetterImageInfo> getLetters(NosachType nosachType, Integer psn);
    void handleUpdateStatus(StatusUpdateRequest statusUpdateRequest);
    void handleTrainStatus(TrainResults trainResults);
    void publishStatus(StatusUpdateRequest statusUpdateRequest);
    void publishTrainStatus(TrainResults trainResults);
    Map<String,StatusUpdateRequest> getUserImagesStatus();
    TrainResults getUserTrainResult();
}
