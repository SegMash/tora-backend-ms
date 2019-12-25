package com.tora.backend.endpoints.rest.core;

import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.TrainApi;
import com.tora.backend.endpoints.rest.api.model.LettersCollection;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    public TrainApiEndpoint(final ToraService toraService, final TrainProcessingConnector trainProcessingConnector) {
        this.toraService=toraService;
        this.trainProcessingConnector=trainProcessingConnector;

    }

    @Override
    public ResponseEntity<Void> trainPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody LettersCollection letters) {
        //toraService.trainPages(letters.getUuids(),letters.getMaxPerLetter(),letters.getExcludePages(), letters.getIncludePages());
        TrainRequest trainRequest=new TrainRequest(new HashSet<>(letters.getIncludePages()),letters.getMaxPerLetter());
        toraService.publishTrainStatus(new TrainResults(
                null,
                null,
                TrainStatusEnum.TRAIN_IN_PROC,
                0,
                null));
        trainProcessingConnector.publish(trainRequest);
        return null;
    }
}
