package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.PreTrainProcessingConnector;
import com.tora.backend.domain.messaging.PreTrainRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.PageTrainStatusEnum;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.TrainApi;
import com.tora.backend.endpoints.rest.api.model.PageTrainInput;
import com.tora.backend.endpoints.rest.api.model.TrainInput;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import static com.tora.backend.common.profiles.ImageProcessingConstants.MAX_LETTERS_PER_PAGE;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class TrainApiEndpoint implements TrainApi {

    private final ToraService toraService;
    private final PreTrainProcessingConnector preTrainProcessingConnector;
    private final SecurityManagerInt securityManager;

    @Autowired
    public TrainApiEndpoint(final ToraService toraService,
                            final PreTrainProcessingConnector preTrainProcessingConnector,
                            final SecurityManagerInt securityManager) {
        this.toraService=toraService;
        this.preTrainProcessingConnector=preTrainProcessingConnector;
        this.securityManager=securityManager;
    }

    @Override
    public ResponseEntity<String> trainFirstPage(@NotNull @ApiParam(value = "", required = true) @Valid @RequestParam(value = "psn", required = true) Integer psn) {
        PreTrainRequest preTrainRequest = new PreTrainRequest(psn, 1, MAX_LETTERS_PER_PAGE,0,100);
        preTrainRequest.setFirstPage(true);
        preTrainRequest.setNeuralNetworkEnum(NeuralNetworkEnum.FIRST_PAGE);
        toraService.updateTrainResults(new TrainResults(
                null,
                null,
                TrainStatusEnum.TRAIN_PENDING,
                null,
                0,
                null,
                CommonMethods.getMachineName()));
        toraService.updatePageTrainStatus(new TrainPageStatus(
                1,
                PageTrainStatusEnum.PRE_TRAIN_PENDING,
                null,
                0,
                null));
        preTrainProcessingConnector.publish(preTrainRequest);
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<String> trainPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody TrainInput trainInput) {
        for (PageTrainInput pageTrainInput : trainInput.getPages()) {
            int psn=pageTrainInput.getPage();
            int part=trainInput.getPart()!=null?trainInput.getPart():0;
            int crossValidationPercent=trainInput.getCrossValidationPercent()!=null?trainInput.getCrossValidationPercent():30;
            PreTrainRequest preTrainRequest = new PreTrainRequest(psn, trainInput.getPages().size(), 100000,part,crossValidationPercent);
            if (null!=pageTrainInput.getPageInfo() && null!=pageTrainInput.getNextPageInfo()) {
                preTrainRequest.setPageData(RestMappers.mapPageInfoToPageData(pageTrainInput.getPageInfo()));
                preTrainRequest.setNextPageData(RestMappers.mapPageInfoToPageData(pageTrainInput.getNextPageInfo()));
            }
            if (trainInput.isPagingTrain()!=null && trainInput.isPagingTrain()) {
                preTrainRequest.setNeuralNetworkEnum(NeuralNetworkEnum.FIRST_PAGE);
            }
            preTrainRequest.setOverride(trainInput.isOverride());

            toraService.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_IN_PROC,
                    null,
                    0,
                    null,
                    CommonMethods.getMachineName()));
            toraService.updatePageTrainStatus(new TrainPageStatus(
                    psn,
                    PageTrainStatusEnum.PRE_TRAIN_PENDING,
                    null,
                    0,
                    null));
            preTrainProcessingConnector.publish(preTrainRequest);
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }
}
