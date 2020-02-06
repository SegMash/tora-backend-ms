package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.StatusApi;
import com.tora.backend.endpoints.rest.api.model.*;
import com.tora.backend.services.api.ToraService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 12/5/2019.
 */
@RestController
public class StatusApiEndPoint implements StatusApi {
    private final ToraService toraService;
    private final int SLEEP_TIME_IN_MILLISECONDS=1000;

    public StatusApiEndPoint(final ToraService toraService) {
        this.toraService=toraService;
    }


    private int getPsn(String key) {
        int psn=Integer.parseInt(key.split("#")[0]);
        return psn;
    }

    @Override
    public ResponseEntity<ActionStatus> getClassifyStatus(@Valid Boolean wait) {
        ActionStatus actionStatus;
        do {
            actionStatus=getActionStatus(false);
            try {
                System.out.println("Sleep Classify Status...");
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && actionStatus!=null && actionStatus.getInProcessPages()>0);
        return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<TrainStatus> getTrainStatus(@Valid Boolean wait) {
        TrainStatus trainStatus;
        do {
            trainStatus=getTrainStatus();
            try {
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<TrainStatus>(trainStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && trainStatus!=null && trainStatus.getTrainStatusCode()!=null && (trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_IN_PROC.name())  || trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_PARTIAL_FINISHED.name())));
        return new ResponseEntity<TrainStatus>(trainStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ActionStatus> getUploadStatus(@Valid Boolean wait) {
        ActionStatus actionStatus;
        do {
            actionStatus=getActionStatus(true);
            try {
                System.out.println("Sleep Upload Status....");
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && actionStatus!=null && actionStatus.getInProcessPages()>0);
        return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.OK);
    }

    private ActionStatus getActionStatus(boolean trainMode) {
        List<StatusUpdateRequest> userStatuses=toraService.getUserImagesStatus();
        if (CommonMethods.isEmpty(userStatuses)) {
            return null;
        }
        ActionStatus actionStatus=new ActionStatus();
        UploadStatusCollection uploadStatusCollection=new UploadStatusCollection();
        int numOfDone=0;
        int numOfFailed=0;
        int numOfInProc=0;
        boolean showTuningParams=false;
        for (StatusUpdateRequest statusUpdateRequest : userStatuses) {
            switch (statusUpdateRequest.getImageStatusEnum()) {
                case PAGE_PROCESSED_READY_FOR_TRAIN:
                    showTuningParams = true;
                    if (trainMode) {
                        numOfDone++;
                    }
                    break;
                case PAGE_CLASSIFIED:
                    if (!trainMode) {
                        numOfDone++;
                    }
                    break;
                case PAGE_PROCESSED_FAILED_FOR_TRAIN:
                case PAGE_PROCESSED_FAIL:
                    showTuningParams=true;
                case PAGE_CLASSIFIED_FAIL:
                    numOfFailed++;
                    break;
                case PAGE_PROCESSED_PRE_CLASSIFIED:
                case PAGE_LOADED_PRE_PROCESSED:
                case PAGE_NOT_LOADED:
                    numOfInProc++;
            }
            UploadStatusResponse uploadStatusResponse=new UploadStatusResponse();
            uploadStatusResponse.setPsn(statusUpdateRequest.getImageMetadata().getPsn());
            uploadStatusResponse.setPageStatusCode(statusUpdateRequest.getImageStatusEnum().name());
            uploadStatusResponse.setPageStatusDescription(statusUpdateRequest.getImageStatusEnum().toString());
            uploadStatusResponse.setAverageLetterWidth(statusUpdateRequest.getImageMetadata().getAvgLetterWidth());
            uploadStatusResponse.setMaxLetterHeight(statusUpdateRequest.getImageMetadata().getMaxLetterHeight());
            if (showTuningParams) {
                uploadStatusResponse.setThreshold(statusUpdateRequest.getImageMetadata().getThreshold());
                uploadStatusResponse.setNumOfExpectedLetters(statusUpdateRequest.getImageMetadata().getNumOfExpectedLetters());
                uploadStatusResponse.setNumOfFetchLetters(statusUpdateRequest.getImageMetadata().getNumOfFetchLetters());
            }
            uploadStatusCollection.add(uploadStatusResponse);
        }
        actionStatus.setDoneProcessPages(numOfDone);
        actionStatus.setFailedProcessPages(numOfFailed);
        actionStatus.setInProcessPages(numOfInProc);
        actionStatus.setUploads(uploadStatusCollection);
        return actionStatus;
    }

    private TrainStatus getTrainStatus() {
        List<TrainPageStatus> trainPageStatuses=toraService.getUserTrainPageStatus();
        TrainResults trainResults=toraService.getUserTrainResult();
        if (CommonMethods.isEmpty(trainPageStatuses)) {
            return null;
        }
        TrainStatus trainStatus=new TrainStatus();

        if (trainResults!=null) {
            trainStatus.setTrainStatusCode(trainResults.getTrainStatusEnum().name());
            String msgFormat = trainResults.getTrainStatusEnum().toString();
            Collection<String> msgParams = trainResults.getTrainStatusEnumParams();
            trainStatus.setTrainStatusMessage(CommonMethods.formatMessage(msgFormat, msgParams));
            trainStatus.setTotalCrossValidation(trainResults.getCrossValidationResult());
            if (trainResults.getBadPages() != null) {
                trainStatus.badPages(new ArrayList<>(trainResults.getBadPages()));
            }
            if (trainResults.getGoodPages() != null) {
                trainStatus.goodPages(new ArrayList<>(trainResults.getGoodPages()));
            }
            Map<ToraCharacterType, Integer> countLetters = trainResults.getCountLettersMap();
            if (countLetters != null) {
                for (ToraCharacterType toraCharacterType : countLetters.keySet()) {
                    TrainStatusLettersSummary trainStatusLettersSummary = new TrainStatusLettersSummary();
                    trainStatusLettersSummary.setLetterType(toraCharacterType.toString());
                    trainStatusLettersSummary.setLetterCount(countLetters.get(toraCharacterType));
                    trainStatus.addLettersSummaryItem(trainStatusLettersSummary);
                }
            }
        }
        TrainPagesCollection trainPagesCollection=new TrainPagesCollection();
        for (TrainPageStatus trainPageStatus : trainPageStatuses) {
            TrainPageResponse trainPageResponse=new TrainPageResponse();
            trainPageResponse.setPsn(trainPageStatus.getPsn());
            trainPageResponse.setPageTrainStatusCode(trainPageStatus.getPageTrainStatusEnum().name());
            trainPageResponse.setPageTrainDescription(CommonMethods.formatMessage(trainPageStatus.getPageTrainStatusEnum().toString(),trainPageStatus.getTrainStatusEnumParams()));
            trainPagesCollection.add(trainPageResponse);
        }
        trainStatus.setTrainPages(trainPagesCollection);
        return trainStatus;
    }
}
