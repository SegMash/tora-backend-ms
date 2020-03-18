package com.tora.backend.services.api;

import com.tora.backend.domain.messaging.*;
import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.ClassifyResponse;

import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/16/2019.
 */
public interface ToraService {
    void uploadImage(ImageProcessingRequest imageProcessingRequest);
    void preTrainPage(PreTrainRequest preTrainRequest);
    void trainPages(TrainRequest trainRequest);
    void postTrain(PostTrainRequest postTrainRequest);
    List<ClassifyResponse> getClassifyResults(List<Integer> psnList);
    void classifyPage(ClassifyProcessingRequest classifyProcessingRequest);

    void classifyPagination(PaginationProcessingRequest paginationProcessingRequest);

    List<LetterImageInfo> getLetters(NosachType nosachType, Integer letterId, Integer letterCount, List<Integer> excludePages);
    Map<String,List<LetterImageInfo>> getLetters(NosachType nosachType, Integer letterCount, List<Integer> excludePages, List<Integer> includePages);
    List<LetterImageInfo> getLetters(NosachType nosachType, Integer psn);
    void updateActionStatus(StatusUpdateRequest statusUpdateRequest);
    void updatePageTrainStatus(TrainPageStatus trainPageStatus);
    void updateTrainResults(TrainResults trainResults);
    List<StatusUpdateRequest> getUserImagesStatus();
    Map<String,TrainResults> getUserTrainResult();
    List<TrainPageStatus> getUserTrainPageStatus();

    ImageMetadata getImageMetadata(int psn);

    void populateUserProfile(int psn);

    List<Integer> getBadPages();
    void fineThresholdTuning(FineTuningRequest fineTuningRequest);
}
