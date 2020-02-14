package com.tora.backend.endpoints.messaging.bindings;

import org.springframework.cloud.stream.annotation.Input;
import org.springframework.messaging.SubscribableChannel;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface PaginationProcessingInputBindings {
    String INPUT = "PaginationProcessingInput";

    @Input(INPUT)
    SubscribableChannel paginationProcessingIn();
}
