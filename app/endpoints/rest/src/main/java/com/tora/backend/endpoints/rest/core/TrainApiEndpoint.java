package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.messaging.TrainResults;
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
import java.util.HashSet;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class TrainApiEndpoint implements TrainApi {

    private final ToraService toraService;
    private final TrainProcessingConnector trainProcessingConnector;
    private final SecurityManagerInt securityManager;

    @Autowired
    public TrainApiEndpoint(final ToraService toraService,
                            final TrainProcessingConnector trainProcessingConnector,
                            final SecurityManagerInt securityManager) {
        this.toraService=toraService;
        this.trainProcessingConnector=trainProcessingConnector;
        this.securityManager=securityManager;
    }

    @Override
    public ResponseEntity<String> trainPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody LettersCollection letters) {
        //toraService.trainPages(letters.getUuids(),letters.getMaxPerLetter(),letters.getExcludePages(), letters.getIncludePages());
        TrainRequest trainRequest=new TrainRequest(new HashSet<>(letters.getIncludePages()),letters.getMaxPerLetter());
        if (!CommonMethods.isEmpty(letters.getFilterLetters())) {
            for (Integer letterInt : letters.getFilterLetters()) {
                trainRequest.addSpecificLetters(ToraCharacterType.forindexNumber(letterInt));
            }
        }
        toraService.updateTrainStatus(new TrainResults(
                null,
                null,
                TrainStatusEnum.TRAIN_IN_PROC,
                null,
                0,
                null));
        trainProcessingConnector.publish(trainRequest);
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }
}
