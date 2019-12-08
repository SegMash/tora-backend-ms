package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.ImageProcessingRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface ImageProcessingConnector {
    void publish(ImageProcessingRequest imageProcessingRequest);
}
