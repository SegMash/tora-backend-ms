package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.PreTrainRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface PreTrainProcessingConnector {
    void publish(PreTrainRequest preTrainRequest);
}
