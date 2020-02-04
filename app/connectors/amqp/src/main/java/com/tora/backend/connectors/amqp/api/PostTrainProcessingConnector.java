package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.PostTrainRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface PostTrainProcessingConnector {
    void publish(PostTrainRequest postTrainRequest);
}
