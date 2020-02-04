package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.PreTrainProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.PreTrainChannelOutputBindings;
import com.tora.backend.domain.messaging.PreTrainRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/7/2019.
 */
@Service
@EnableBinding(PreTrainChannelOutputBindings.class)
public class PreTrainProcessingConnectorImpl implements PreTrainProcessingConnector {
    private final PreTrainChannelOutputBindings preTrainChannelOutputBindings;

    public PreTrainProcessingConnectorImpl(final PreTrainChannelOutputBindings preTrainChannelOutputBindings) {
        this.preTrainChannelOutputBindings=preTrainChannelOutputBindings;
    }
    @Override
    public void publish(PreTrainRequest preTrainRequest) {
        preTrainChannelOutputBindings.preTrainQueueOut().send(MessageBuilder.withPayload(preTrainRequest).build());
    }
}
