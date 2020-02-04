package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.PreTrainProcessingConnector;
import com.tora.backend.domain.messaging.PreTrainRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.PageTrainStatusEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.TrainApi;
import com.tora.backend.endpoints.rest.api.model.LettersCollection;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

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
    public ResponseEntity<String> trainPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody LettersCollection letters) {

        for (Integer psn : letters.getIncludePages()) {

            PreTrainRequest preTrainRequest = new PreTrainRequest(psn, letters.getIncludePages().size(), letters.getMaxPerLetter());
            if (!CommonMethods.isEmpty(letters.getFilterLetters())) {
                for (Integer letterInt : letters.getFilterLetters()) {
                    preTrainRequest.addSpecificLetters(ToraCharacterType.forindexNumber(letterInt));
                }
            }
            toraService.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_IN_PROC,
                    null,
                    0,
                    null));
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
