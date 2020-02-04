package com.tora.backend.connectors.amqp.bindings;

import org.springframework.cloud.stream.annotation.Output;
import org.springframework.messaging.MessageChannel;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public interface PreTrainChannelOutputBindings {
    String OUTPUT = "PreTrainChannelOutput";

    @Output(OUTPUT)
    MessageChannel preTrainQueueOut();
}
