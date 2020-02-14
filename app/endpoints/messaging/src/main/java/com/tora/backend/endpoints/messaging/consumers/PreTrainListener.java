package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.messaging.PreTrainRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.model.enums.PageTrainStatusEnum;
import com.tora.backend.endpoints.messaging.bindings.PreTrainChannelInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(PreTrainChannelInputBindings.class)
public class PreTrainListener {

    private final ToraService toraService;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public PreTrainListener(final ToraService toraService) {
        this.toraService=toraService;
    }

    @StreamListener(target = PreTrainChannelInputBindings.INPUT)
    public void handle(PreTrainRequest preTrainRequest) {
        logger.info(String.format("Accept (pre)trainProcessingRequest. Pages: %d. Part: %d",preTrainRequest.getPsn(),preTrainRequest.getPart()));
        try {
            toraService.updatePageTrainStatus(new TrainPageStatus(
                    preTrainRequest.getPsn(),
                    PageTrainStatusEnum.PRE_TRAIN_IN_PROC,
                    null,
                    0,
                    null));
            toraService.preTrainPage(preTrainRequest);
        } catch (Throwable e) {
            toraService.updatePageTrainStatus(new TrainPageStatus(
                    preTrainRequest.getPsn(),
                    PageTrainStatusEnum.PRE_TRAIN_FAILED,
                    null,
                    0,
                    null));
            logger.error(e.getMessage(),e);
            return;
        }
    }
}
