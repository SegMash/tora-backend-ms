package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.messaging.PostTrainRequest;
import com.tora.backend.endpoints.messaging.bindings.PostTrainChannelInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(PostTrainChannelInputBindings.class)
public class PostTrainListener {

    private final ToraService toraService;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public PostTrainListener(final ToraService toraService) {
        this.toraService=toraService;
    }

    @StreamListener(target = PostTrainChannelInputBindings.INPUT)
    public void handle(PostTrainRequest postTrainRequest) {
        logger.info("Accept (post)trainProcessingRequest. Result: " + postTrainRequest.getCrossValidationResult());

        try {
            toraService.postTrain(postTrainRequest);
        } catch (Throwable e) {
            logger.error(e.getMessage(),e);
            return;
        }
    }
}
