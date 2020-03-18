package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.FineTuningConnector;
import com.tora.backend.connectors.amqp.bindings.FineTuningOutputBindings;
import com.tora.backend.domain.messaging.FineTuningRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 3/12/2020.
 */
@Service
@EnableBinding(FineTuningOutputBindings.class)
public class FineTuningConnectorImpl implements FineTuningConnector {
    private final FineTuningOutputBindings fineTuningOutputBindings;

    public FineTuningConnectorImpl(final FineTuningOutputBindings fineTuningOutputBindings) {
        this.fineTuningOutputBindings=fineTuningOutputBindings;
    }

    @Override
    public void publish(FineTuningRequest fineTuningRequest) {
        fineTuningOutputBindings.fineTuningQueueOut().send(MessageBuilder.withPayload(fineTuningRequest).build());
    }
}
