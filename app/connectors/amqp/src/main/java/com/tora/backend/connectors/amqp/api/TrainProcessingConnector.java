package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.TrainRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface TrainProcessingConnector {
    void publish(TrainRequest trainRequest);
}
