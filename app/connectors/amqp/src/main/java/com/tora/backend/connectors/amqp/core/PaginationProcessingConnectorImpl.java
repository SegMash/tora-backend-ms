package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.PaginationProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.PaginationProcessingOutputBindings;
import com.tora.backend.domain.messaging.PaginationProcessingRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 2/10/2020.
 */
@Service
@EnableBinding(PaginationProcessingOutputBindings.class)
public class PaginationProcessingConnectorImpl implements PaginationProcessingConnector {
    private final PaginationProcessingOutputBindings paginationProcessingOutputBindings;

    public PaginationProcessingConnectorImpl(final PaginationProcessingOutputBindings paginationProcessingOutputBindings) {
        this.paginationProcessingOutputBindings=paginationProcessingOutputBindings;
    }
    @Override
    public void publish(PaginationProcessingRequest paginationProcessingRequest) {
        paginationProcessingOutputBindings.paginationQueueOut().send(MessageBuilder.withPayload(paginationProcessingRequest).build());
    }
}
