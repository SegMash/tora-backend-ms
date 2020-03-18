package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.FineTuningRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.endpoints.messaging.bindings.FineTuningInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(FineTuningInputBindings.class)
public class FineTuningListener {

    private final ToraService toraService;
    private final UserProfileHolder userProfileHolder;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public FineTuningListener(final ToraService toraService,
                              final UserProfileHolder userProfileHolder) {
        this.toraService=toraService;
        this.userProfileHolder=userProfileHolder;
    }

    @StreamListener(target = FineTuningInputBindings.INPUT)
    public void handle(FineTuningRequest fineTuningRequest) {
        logger.info(String.format("Accept fineTuningRequest page : %d",fineTuningRequest.getPsn()));
        userProfileHolder.setUserProfile(fineTuningRequest.getUserProfile());
        toraService.updateActionStatus(new StatusUpdateRequest(
                fineTuningRequest.getPsn(),
                ImageStatusEnum.PAGE_PROCESS_FINE_THRESHOLD_TUNING));
        try {
            toraService.fineThresholdTuning(fineTuningRequest);
            toraService.updateActionStatus(new StatusUpdateRequest(
                    fineTuningRequest.getPsn(),
                    ImageStatusEnum.PAGE_PASS_FINE_THRESHOLD_TUNING));
        } catch (RuntimeException e) {
        //TODO - don't catch all exceptions. Only logic exceptions. System/network exception should be throw to messaging system, and then there will be retry.
        //Broker retry policy default is 3.
            toraService.updateActionStatus(new StatusUpdateRequest(
                    fineTuningRequest.getPsn(),
                    ImageStatusEnum.PAGE_FAIL_FINE_THRESHOLD_TUNING));
            logger.error(e.getMessage(),e);
            return;
        }
    }
}
