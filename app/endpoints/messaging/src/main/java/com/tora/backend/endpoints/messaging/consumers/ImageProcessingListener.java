package com.tora.backend.endpoints.messaging.consumers;

/**
 * Created by SEGEVM on 12/4/2019.
 */

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.ClassifyProcessingConnector;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ImageProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.endpoints.messaging.bindings.ImageProcessingInputBindings;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;

@EnableBinding(ImageProcessingInputBindings.class)
public class ImageProcessingListener {

    private final ToraService toraService;
    private final UserProfileHolder userProfileHolder;
    private final ClassifyProcessingConnector classifyProcessingConnector;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    public ImageProcessingListener(final ToraService toraService,
                                   final UserProfileHolder userProfileHolder,
                                   final ClassifyProcessingConnector classifyProcessingConnector) {
        this.toraService=toraService;
        this.userProfileHolder=userProfileHolder;
        this.classifyProcessingConnector=classifyProcessingConnector;
    }

    @StreamListener(target = ImageProcessingInputBindings.INPUT)
    public void handle(ImageProcessingRequest imageProcessingRequest) {
        logger.info("Accept imageProcessingRequest: " + imageProcessingRequest.toString());
        userProfileHolder.setUserProfile(imageProcessingRequest.getUserProfile());
        UploadResponse uploadResponse=null;
        try {
            uploadResponse = toraService.uploadImage(imageProcessingRequest);
        } catch (RuntimeException e) {
            //TODO - don't catch all exceptions. Only logic exceptions. System/network exception should be throw to messaging system, and then there will be retry.
            //Broker retry policy default is 3.
            toraService.updateUploadStatus(new StatusUpdateRequest(
                    new ImageMetadata(
                            imageProcessingRequest.getPsn(),
                            imageProcessingRequest.getNosachType(),
                            userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                            userProfileHolder.getUserProfile().getMaxOfLetterHeight()),
                    ImageStatusEnum.PAGE_PROCESSED_FAIL));
            logger.error(e.getMessage(),e);
            return;
        }
        /*if (imageProcessingRequest.isDoClassify()) {
            logger.info("Send upload response to classify");
            ClassifyProcessingRequest classifyProcessingRequest=new ClassifyProcessingRequest(
                    userProfileHolder.getUserProfile(),
                    imageProcessingRequest.getPsn(),
                    uploadResponse.getListOfLetters(),
                    imageProcessingRequest.getImageBytes()
            );
            toraService.updateUploadStatus(new StatusUpdateRequest(
                    new ImageMetadata(
                            imageProcessingRequest.getPsn(),
                            imageProcessingRequest.getNosachType(),
                            userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                            userProfileHolder.getUserProfile().getMaxOfLetterHeight()),
                    ImageStatusEnum.PAGE_PROCESSED_PRE_CLASSIFIED));
            classifyProcessingConnector.publish(classifyProcessingRequest);
        } else {*/
            if (CommonMethods.isEmpty(uploadResponse.getListOfLetters())
                    || uploadResponse.getListOfLetters().size()!=uploadResponse.getNumOfExpectedLetters()) {
                toraService.updateUploadStatus(new StatusUpdateRequest(
                        new ImageMetadata(
                                imageProcessingRequest.getPsn(),
                                imageProcessingRequest.getNosachType(),
                                userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                                userProfileHolder.getUserProfile().getMaxOfLetterHeight(),
                                uploadResponse.getThreshold(),
                                uploadResponse.getNumOfExpectedLetters(),
                                uploadResponse.getListOfLetters().size()),
                        ImageStatusEnum.PAGE_PROCESSED_FAILED_FOR_TRAIN));

            } else {
                toraService.updateUploadStatus(new StatusUpdateRequest(
                        new ImageMetadata(
                                imageProcessingRequest.getPsn(),
                                imageProcessingRequest.getNosachType(),
                                userProfileHolder.getUserProfile().getAverageOfLetterWidth(),
                                userProfileHolder.getUserProfile().getMaxOfLetterHeight(),
                                uploadResponse.getThreshold(),
                                uploadResponse.getNumOfExpectedLetters(),
                                uploadResponse.getListOfLetters().size()),
                        ImageStatusEnum.PAGE_PROCESSED_READY_FOR_TRAIN));
            }
        //}
    }
}
