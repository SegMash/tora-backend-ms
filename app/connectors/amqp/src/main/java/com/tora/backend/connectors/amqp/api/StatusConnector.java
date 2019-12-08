package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface StatusConnector {
    void publish(StatusUpdateRequest statusUpdateRequest);
    void publish(TrainResults trainResults);
}
