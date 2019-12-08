package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.ClassifyProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.ImageProcessingOutputBindings;
import com.tora.backend.domain.messaging.ClassifyProcessingRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/4/2019.
 */
@Service
@EnableBinding(ImageProcessingOutputBindings.class)
public class ClassifyProcessingConnectorImpl implements ClassifyProcessingConnector {
    private final ImageProcessingOutputBindings imageProcessingOutputBindings;

    public ClassifyProcessingConnectorImpl(final ImageProcessingOutputBindings imageProcessingOutputBindings) {
        this.imageProcessingOutputBindings = imageProcessingOutputBindings;
    }

    @Override
    public void publish(ClassifyProcessingRequest classifyProcessingRequest) {
        imageProcessingOutputBindings.classifyQueueOut().send(MessageBuilder.withPayload(classifyProcessingRequest).build());
    }
}
