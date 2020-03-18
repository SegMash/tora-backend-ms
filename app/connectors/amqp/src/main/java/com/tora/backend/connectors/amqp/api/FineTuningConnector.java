package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.FineTuningRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface FineTuningConnector {
    void publish(FineTuningRequest fineTuningRequest);
}
