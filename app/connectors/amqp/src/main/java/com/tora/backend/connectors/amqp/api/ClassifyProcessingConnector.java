package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.ClassifyProcessingRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface ClassifyProcessingConnector {
    void publish(ClassifyProcessingRequest classifyProcessingRequest);
}
