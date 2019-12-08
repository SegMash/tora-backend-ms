package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.TrainProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.TrainChannelOutputBindings;
import com.tora.backend.domain.messaging.TrainRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/7/2019.
 */
@Service
@EnableBinding(TrainChannelOutputBindings.class)
public class TrainProcessingConnectorImpl implements TrainProcessingConnector {
    private final TrainChannelOutputBindings trainChannelOutputBindings;

    public TrainProcessingConnectorImpl(final TrainChannelOutputBindings trainChannelOutputBindings) {
        this.trainChannelOutputBindings=trainChannelOutputBindings;
    }
    @Override
    public void publish(TrainRequest trainRequest) {
        trainChannelOutputBindings.trainQueueOut().send(MessageBuilder.withPayload(trainRequest).build());
    }
}
