package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.PageData;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.domain.model.image.ImageMetadata;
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

import static com.tora.backend.common.profiles.ImageProcessingConstants.DEFAULT_FIRST_LINE_SIZE;

/**
 * Created by SEGEVM on 12/5/2019.
 */
@RestController
public class StatusApiEndPoint implements StatusApi {
    private final ToraService toraService;
    private final ToraDataManager toraDataManager;
    private final int SLEEP_TIME_IN_MILLISECONDS=1000;

    public StatusApiEndPoint(final ToraService toraService,
                             final ToraDataManager toraDataManager) {
        this.toraService=toraService;
        this.toraDataManager=toraDataManager;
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
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && actionStatus!=null && actionStatus.getInProcessPages()>0);
        return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ActionStatus> getFineTuningStatus(@Valid Boolean wait) {
        ActionStatus actionStatus;
        do {
            actionStatus=getActionStatus(false);
            try {
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
        } while (wait && actionStatus!=null && actionStatus.getInProcessPages()>0);
        return new ResponseEntity<ActionStatus>(actionStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ActionStatus> getPagingStatus(@Valid Boolean wait) {
        return getClassifyStatus(wait);
    }

    @Override
    public ResponseEntity<FullTrainStatus> getTrainStatus(@Valid Boolean wait) {
        FullTrainStatus fullTrainStatus;
        boolean checkAllFinished=true;
        do {
            fullTrainStatus=getTrainStatus();
            try {
                Thread.sleep(SLEEP_TIME_IN_MILLISECONDS);
            } catch (InterruptedException e) {
                return new ResponseEntity<FullTrainStatus>(fullTrainStatus, HttpStatus.INTERNAL_SERVER_ERROR);
            }
            checkAllFinished=true;
            for (TrainStatus trainStatus : fullTrainStatus.getHostTrainStatus()) {
                //checkAllFinished=checkAllFinished && trainStatus!=null && trainStatus.getTrainStatusCode()!=null && (!trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_PENDING.name())  && !trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_IN_PROC.name()) && !trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_PARTIAL_FINISHED.name()));
                checkAllFinished=checkAllFinished && trainStatus!=null && trainStatus.getTrainStatusCode()!=null && (!trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_PENDING.name())  && !trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_IN_PROC.name()) && !trainStatus.getTrainStatusCode().equals(TrainStatusEnum.TRAIN_PARTIAL_FINISHED.name()));
            }
        } while (wait && !checkAllFinished);
        return new ResponseEntity<FullTrainStatus>(fullTrainStatus, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ActionStatus> getUploadStatus(@Valid Boolean wait) {
        ActionStatus actionStatus;
        do {
            actionStatus=getActionStatus(true);
            try {
                //System.out.println("Sleep Upload Status....");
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
                case PAGE_PAGINATION_SUCCESS:
                case PAGE_PASS_FINE_THRESHOLD_TUNING:
                    showTuningParams = true;
                    if (!trainMode) {
                        numOfDone++;
                    }
                    break;
                case PAGE_PROCESSED_FAILED_FOR_TRAIN:
                case PAGE_PROCESSED_FAIL:
                    showTuningParams=true;
                case PAGE_CLASSIFIED_FAIL:
                case PAGE_PAGINATION_FAILED:
                case PAGE_FAIL_FINE_THRESHOLD_TUNING:
                    numOfFailed++;
                    break;
                case PAGE_PROCESSED_PRE_CLASSIFIED:
                case PAGE_LOADED_PRE_PROCESSED:
                case PAGE_NOT_LOADED:
                case PAGE_PAGINATION_PENDING:
                case PAGE_PROCESS_FINE_THRESHOLD_TUNING:
                case PAGE_PRE_PAGINATION:
                case PAGE_PRE_FINE_THRESHOLD_TUNING:
                    numOfInProc++;
            }
            UploadStatusResponse uploadStatusResponse=new UploadStatusResponse();
            uploadStatusResponse.setPsn(statusUpdateRequest.getPsn());
            uploadStatusResponse.setPageStatusCode(statusUpdateRequest.getImageStatusEnum().name());
            uploadStatusResponse.setPageStatusDescription(statusUpdateRequest.getImageStatusEnum().toString());

            ImageMetadata imageMetadata=toraService.getImageMetadata(statusUpdateRequest.getPsn());
            if (imageMetadata!=null) {
                uploadStatusResponse.setAverageLetterWidth(imageMetadata.getAvgLetterWidth());
                uploadStatusResponse.setMaxLetterHeight(imageMetadata.getMaxLetterHeight());
                //if (showTuningParams) {
                    uploadStatusResponse.setThreshold(imageMetadata.getThreshold());
                    uploadStatusResponse.setNumOfExpectedLetters(imageMetadata.getNumOfExpectedLetters());
                    uploadStatusResponse.setNumOfFetchLetters(imageMetadata.getNumOfFetchLetters());
                //}
                //update page info
                if (imageMetadata.getPageData() != null && imageMetadata.getPageData().getHumashType() != null) {
                    PageData pageData = imageMetadata.getPageData();
                    UploadStatusResponsePageInfo uploadStatusResponsePageInfo = new UploadStatusResponsePageInfo();
                    uploadStatusResponsePageInfo.bookTitle(pageData.getHumashType().toString());
                    uploadStatusResponsePageInfo.perek(pageData.getPerekType().toString());
                    uploadStatusResponsePageInfo.pasuk(pageData.getPasukType().toString());
                    uploadStatusResponsePageInfo.word(pageData.getWordIndex());
                    uploadStatusResponsePageInfo.lines(pageData.getNumOfLines());
                    int firstLineSize = DEFAULT_FIRST_LINE_SIZE;
                    if (pageData.getFirstLineSize() > 0) {
                        firstLineSize = pageData.getFirstLineSize();
                    }
                    uploadStatusResponsePageInfo.startWith(
                            toraDataManager.getSectionText(imageMetadata.getNosachType(), pageData, 0, firstLineSize));
                    uploadStatusResponse.setPageInfo(uploadStatusResponsePageInfo);
                }
            }
            uploadStatusCollection.add(uploadStatusResponse);


        }
        actionStatus.setDoneProcessPages(numOfDone);
        actionStatus.setFailedProcessPages(numOfFailed);
        actionStatus.setInProcessPages(numOfInProc);
        actionStatus.setUploads(uploadStatusCollection);
        return actionStatus;
    }

    private FullTrainStatus getTrainStatus() {
        List<TrainPageStatus> trainPageStatuses=toraService.getUserTrainPageStatus();
        Map<String,TrainResults> mapHostIdTrainResults=toraService.getUserTrainResult();
        if (CommonMethods.isEmpty(trainPageStatuses)) {
            return null;
        }
        FullTrainStatus fullTrainStatus=new FullTrainStatus();
        MapHostTrainStatus mapHostTrainStatus=new MapHostTrainStatus();
        if (mapHostIdTrainResults!=null) {
            for (Map.Entry<String, TrainResults> mapEntry : mapHostIdTrainResults.entrySet()) {
                String hostId = mapEntry.getKey();
                TrainResults trainResults = mapEntry.getValue();
                TrainStatus trainStatus = new TrainStatus();
                trainStatus.setHostId(hostId);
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
                mapHostTrainStatus.add(trainStatus);
            }
            TrainPagesCollection trainPagesCollection = new TrainPagesCollection();
            for (TrainPageStatus trainPageStatus : trainPageStatuses) {
                TrainPageResponse trainPageResponse = new TrainPageResponse();
                trainPageResponse.setPsn(trainPageStatus.getPsn());
                trainPageResponse.setPageTrainStatusCode(trainPageStatus.getPageTrainStatusEnum().name());
                trainPageResponse.setPageTrainDescription(CommonMethods.formatMessage(trainPageStatus.getPageTrainStatusEnum().toString(), trainPageStatus.getTrainStatusEnumParams()));
                trainPageResponse.setPageCrossValidation(trainPageStatus.getCrossValidationResult());
                trainPagesCollection.add(trainPageResponse);
            }
            fullTrainStatus.setTrainPages(trainPagesCollection);
            fullTrainStatus.setHostTrainStatus(mapHostTrainStatus);
        }
        return fullTrainStatus;
    }
}
