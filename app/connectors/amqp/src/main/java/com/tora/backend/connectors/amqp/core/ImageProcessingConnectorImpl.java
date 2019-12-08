package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.ImageProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.ManagerApiOutputBindings;
import com.tora.backend.domain.messaging.ImageProcessingRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/4/2019.
 */
@Service
@EnableBinding(ManagerApiOutputBindings.class)
public class ImageProcessingConnectorImpl implements ImageProcessingConnector {
    private final ManagerApiOutputBindings managerApiOutputBindings;

    public ImageProcessingConnectorImpl(final ManagerApiOutputBindings managerApiOutputBindings) {
        this.managerApiOutputBindings = managerApiOutputBindings;
    }
    @Override
    public void publish(ImageProcessingRequest imageProcessingRequest) {
        managerApiOutputBindings.imageQueueOut().send(MessageBuilder.withPayload(imageProcessingRequest).build());
    }
}
