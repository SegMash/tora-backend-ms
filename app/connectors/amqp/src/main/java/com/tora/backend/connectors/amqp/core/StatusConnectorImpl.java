package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.StatusConnector;
import com.tora.backend.connectors.amqp.bindings.StatusOutputBindings;
import com.tora.backend.domain.messaging.MessageHeaders;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.messaging.TrainResults;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/5/2019.
 */
@Service
@EnableBinding(StatusOutputBindings.class)
public class StatusConnectorImpl implements StatusConnector {
    private final StatusOutputBindings statusOutputBindings;

    public StatusConnectorImpl(final StatusOutputBindings statusOutputBindings) {
        this.statusOutputBindings=statusOutputBindings;
    }
    @Override
    public void publish(StatusUpdateRequest statusUpdateRequest) {
        statusOutputBindings.statusQueueOut().send(MessageBuilder.withPayload(statusUpdateRequest)
                .setHeader(MessageHeaders.STATUS_HEADER_KEY,MessageHeaders.UPLOAD_STATUS_HEADER_VALUE)
                .build());
    }

    @Override
    public void publish(TrainResults trainResults) {
        statusOutputBindings.statusQueueOut().send(MessageBuilder.withPayload(trainResults)
                .setHeader(MessageHeaders.STATUS_HEADER_KEY,MessageHeaders.TRAIN_STATUS_HEADER_VALUE)
                .build());
    }
}
