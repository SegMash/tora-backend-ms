package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.endpoints.messaging.bindings.StatusInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(StatusInputBindings.class)
public class StatusUpdateListener {

    private final ToraService toraService;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public StatusUpdateListener(final ToraService toraService) {
        this.toraService=toraService;
    }

    @StreamListener(target = StatusInputBindings.INPUT, condition = "headers['STATUS_TYPE']=='UPLOAD_STATUS'")
    public void handle(StatusUpdateRequest statusUpdateRequest) {
        logger.info("Accept statusUpdateRequest: " + statusUpdateRequest.toString());
        toraService.handleUpdateStatus(statusUpdateRequest);
    }

    @StreamListener(target = StatusInputBindings.INPUT, condition = "headers['STATUS_TYPE']=='TRAIN_STATUS'")
    public void handle(TrainResults trainResults) {
        logger.info("Accept statusUpdateRequest: " + trainResults.toString());
        toraService.handleTrainStatus(trainResults);
    }
}
