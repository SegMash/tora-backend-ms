package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.messaging.TrainRequest;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.messaging.bindings.TrainChannelInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(TrainChannelInputBindings.class)
public class TrainListener {

    private final ToraService toraService;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public TrainListener(final ToraService toraService) {
        this.toraService=toraService;
    }

    @StreamListener(target = TrainChannelInputBindings.INPUT)
    public void handle(TrainRequest trainRequest) {
        logger.info("Accept trainProcessingRequest: " + trainRequest.toString());
        try {
            toraService.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_IN_PROC,
                    null,
                    0,
                    null,
                    CommonMethods.getMachineName()));
            toraService.trainPages(trainRequest);
            logger.info("Train Done.");
        } catch (Throwable e) {
            //TODO - update train results somehow...
            logger.error(e.getMessage(),e);
            return;
        }
    }
}
