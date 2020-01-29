package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ClassifyProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.endpoints.messaging.bindings.ClassifyProcessingInputBindings;
import com.tora.backend.exceptions.ToraApplicationException;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(ClassifyProcessingInputBindings.class)
public class ClassifyProcessingListener {

    private final ToraService toraService;
    private final UserProfileHolder userProfileHolder;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public ClassifyProcessingListener(final ToraService toraService,
                                      final UserProfileHolder userProfileHolder) {
        this.toraService=toraService;
        this.userProfileHolder=userProfileHolder;
    }

    @StreamListener(target = ClassifyProcessingInputBindings.INPUT)
    public void handle(ClassifyProcessingRequest classifyProcessingRequest) {
        logger.info("Accept classifyProcessingRequest: " + classifyProcessingRequest.toString());
        try {
            userProfileHolder.setUserProfile(classifyProcessingRequest.getUserProfile());
            toraService.populateUserProfile(classifyProcessingRequest.getPsn());
            toraService.classifyPage(classifyProcessingRequest);
        } catch (ToraApplicationException e) {
            logger.error(e.getMessage(),e);
            return;

        } catch (RuntimeException e) {
            toraService.updateUploadStatus(new StatusUpdateRequest(
                    new ImageMetadata(
                        classifyProcessingRequest.getPsn(),
                        userProfileHolder.getUserProfile().getNosachType(),
                        userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                        userProfileHolder.getUserProfile().getMaxOfLetterHeight()),
                    ImageStatusEnum.PAGE_CLASSIFIED_FAIL));
            logger.error(e.getMessage(),e);
            return;
        }
        toraService.updateUploadStatus(new StatusUpdateRequest(
                new ImageMetadata(
                        classifyProcessingRequest.getPsn(),
                        userProfileHolder.getUserProfile().getNosachType(),
                        userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                        userProfileHolder.getUserProfile().getMaxOfLetterHeight()),
                ImageStatusEnum.PAGE_CLASSIFIED));
    }
}
