package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.StatusApi;
import com.tora.backend.endpoints.rest.api.model.*;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.ArrayList;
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
    public ResponseEntity<TrainStatus> getTrainStatus(@ApiParam(value = "wait for all OK or FAILED") @Valid @RequestParam(value = "wait", required = false) Boolean wait) {
        TrainStatus trainStatus;
        do {
            trainStatus=getTrainStatus();
            try {
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<TrainStatus>(trainStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && trainStatus!=null && trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_IN_PROC.name()));
        return new ResponseEntity<TrainStatus>(trainStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ActionStatus> getUploadStatus(@ApiParam(value = "wait for all OK or FAILED") @Valid @RequestParam(value = "wait", required = false) Boolean wait) {
        ActionStatus actionStatus;
        do {
            actionStatus=getActionStatus();
            try {
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && actionStatus!=null && actionStatus.getInProcessPages()>0);
        return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.OK);
    }

    private ActionStatus getActionStatus() {
        Map<String,StatusUpdateRequest> userStatuses=toraService.getUserImagesStatus();
        if (userStatuses==null) {
            return null;
        }
        ActionStatus actionStatus=new ActionStatus();
        UploadStatusCollection uploadStatusCollection=new UploadStatusCollection();
        int numOfDone=0;
        int numOfFailed=0;
        int numOfInProc=0;
        boolean showTuningParams=false;
        for (String key : userStatuses.keySet()) {
            switch (userStatuses.get(key).getImageStatusEnum()) {
                case PAGE_PROCESSED_READY_FOR_TRAIN:
                    showTuningParams=true;
                case PAGE_CLASSIFIED:
                    numOfDone++;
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
            uploadStatusResponse.setPsn(getPsn(key));
            uploadStatusResponse.setPageStatusCode(userStatuses.get(key).getImageStatusEnum().name());
            uploadStatusResponse.setPageStatusDescription(userStatuses.get(key).getImageStatusEnum().toString());
            uploadStatusResponse.setAverageLetterWidth(userStatuses.get(key).getAvgLetterWidth());
            uploadStatusResponse.setMaxLetterHeight(userStatuses.get(key).getMaxLetterHeight());
            if (showTuningParams) {
                uploadStatusResponse.setThreshold(userStatuses.get(key).getThreshold());
                uploadStatusResponse.setNumOfExpectedLetters(userStatuses.get(key).getNumOfExpectedLetters());
                uploadStatusResponse.setNumOfFetchLetters(userStatuses.get(key).getNumOfFetchLetters());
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
        TrainResults trainResults=toraService.getUserTrainResult();
        if (trainResults==null) {
            return null;
        }
        TrainStatus trainStatus=new TrainStatus();
        trainStatus.setTrainStatusCode(trainResults.getTrainStatusEnum().name());
        trainStatus.setTrainStatusMessage(trainResults.getTrainStatusEnum().toString());
        trainStatus.setCrossValidation(trainResults.getCrossValidationResult());
        if (trainResults.getBadPages()!=null) {
            trainStatus.badPages(new ArrayList<>(trainResults.getBadPages()));
        }
        if (trainResults.getGoodPages()!=null) {
            trainStatus.goodPages(new ArrayList<>(trainResults.getGoodPages()));
        }
        Map<ToraCharacterType, Integer> countLetters=trainResults.getCountLettersMap();
        if (countLetters!=null) {
            for (ToraCharacterType toraCharacterType : countLetters.keySet()) {
                TrainStatusLettersSummary trainStatusLettersSummary=new TrainStatusLettersSummary();
                trainStatusLettersSummary.setLetterType(toraCharacterType.toString());
                trainStatusLettersSummary.setLetterCount(countLetters.get(toraCharacterType));
                trainStatus.addLettersSummaryItem(trainStatusLettersSummary);
            }
        }
        return trainStatus;
    }
}
