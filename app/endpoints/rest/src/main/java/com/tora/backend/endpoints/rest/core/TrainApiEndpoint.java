package com.tora.backend.endpoints.rest.core;

import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.TrainApiDelegate;
import com.tora.backend.endpoints.rest.api.model.LettersCollection;
import com.tora.backend.services.api.ToraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.HashSet;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@Service
public class TrainApiEndpoint implements TrainApiDelegate {

    private final ToraService toraService;
    private final TrainProcessingConnector trainProcessingConnector;

    @Autowired
    public TrainApiEndpoint(final ToraService toraService, final TrainProcessingConnector trainProcessingConnector) {
        this.toraService=toraService;
        this.trainProcessingConnector=trainProcessingConnector;

    }

    @Override
    public ResponseEntity<Void> trainPages(LettersCollection letters) {
        //toraService.trainPages(letters.getUuids(),letters.getMaxPerLetter(),letters.getExcludePages(), letters.getIncludePages());
        TrainRequest trainRequest=new TrainRequest(new HashSet<>(letters.getIncludePages()));
        toraService.publishTrainStatus(new TrainResults(
                null,
                null,
                TrainStatusEnum.TRAIN_IN_PROC,
                0));
        trainProcessingConnector.publish(trainRequest);
        return null;
    }
}
