package com.tora.backend.connectors.amqp.core;

import com.tora.backend.connectors.amqp.api.PostTrainProcessingConnector;
import com.tora.backend.connectors.amqp.bindings.PostTrainChannelOutputBindings;
import com.tora.backend.domain.messaging.PostTrainRequest;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 12/7/2019.
 */
@Service
@EnableBinding(PostTrainChannelOutputBindings.class)
public class PostTrainProcessingConnectorImpl implements PostTrainProcessingConnector {
    private final PostTrainChannelOutputBindings postTrainChannelOutputBindings;

    public PostTrainProcessingConnectorImpl(final PostTrainChannelOutputBindings postTrainChannelOutputBindings) {
        this.postTrainChannelOutputBindings=postTrainChannelOutputBindings;
    }
    @Override
    public void publish(PostTrainRequest postTrainRequest) {
        postTrainChannelOutputBindings.postTrainQueueOut().send(MessageBuilder.withPayload(postTrainRequest).build());
    }
}
