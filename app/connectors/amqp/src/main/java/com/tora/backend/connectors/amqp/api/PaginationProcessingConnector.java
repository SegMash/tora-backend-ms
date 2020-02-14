package com.tora.backend.connectors.amqp.api;

import com.tora.backend.domain.messaging.PaginationProcessingRequest;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface PaginationProcessingConnector {
    void publish(PaginationProcessingRequest paginationProcessingRequest);
}
