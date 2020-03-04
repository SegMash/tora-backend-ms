package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.PaginationProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.endpoints.messaging.bindings.PaginationProcessingInputBindings;
import com.tora.backend.exceptions.ToraApplicationException;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(PaginationProcessingInputBindings.class)
public class PaginationProcessingListener {

    private final ToraService toraService;
    private final UserProfileHolder userProfileHolder;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public PaginationProcessingListener(final ToraService toraService,
                                        final UserProfileHolder userProfileHolder) {
        this.toraService=toraService;
        this.userProfileHolder=userProfileHolder;
    }

    @StreamListener(target = PaginationProcessingInputBindings.INPUT)
    public void handle(PaginationProcessingRequest paginationProcessingRequest) {
        logger.info("Accept paginationProcessingRequest: " + paginationProcessingRequest.toString());
        try {
            toraService.classifyPagination(paginationProcessingRequest);
            logger.info(String.format("Pagination Of Page %d Done!",paginationProcessingRequest.getPsn()));
        } catch (ToraApplicationException e) {
            logger.error(e.getMessage(),e);
            return;

        } catch (RuntimeException e) {
            toraService.updateActionStatus(new StatusUpdateRequest(
                    paginationProcessingRequest.getPsn(),
                    ImageStatusEnum.PAGE_PAGINATION_FAILED));
            logger.error(e.getMessage(),e);
            return;
        }
        /*toraService.updateActionStatus(new StatusUpdateRequest(
                new ImageMetadata(
                        classifyProcessingRequest.getPsn(),
                        userProfileHolder.getUserProfile().getNosachType(),
                        userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                        userProfileHolder.getUserProfile().getMaxOfLetterHeight()),
                ImageStatusEnum.PAGE_CLASSIFIED));*/
    }
}
