package com.tora.backend.endpoints.rest.core;

import com.tora.backend.connectors.amqp.api.ImageProcessingConnector;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ImageProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.endpoints.rest.api.interfaces.ImagesApi;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class ImageApiEndpoint implements ImagesApi {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserProfileHolder userProfileHolder;

    private final ToraService toraService;
    private final ImageProcessingConnector imageProcessingConnector;
    private final SecurityManagerInt securityManager;

    @Autowired
    public ImageApiEndpoint(final ToraService toraService,
                            final UserProfileHolder userProfileHolder,
                            final ImageProcessingConnector imageProcessingConnector,
                            final SecurityManagerInt securityManager) {
        this.toraService = toraService;
        this.userProfileHolder=userProfileHolder;
        this.imageProcessingConnector = imageProcessingConnector;
        this.securityManager = securityManager;
    }

    @Override
    public ResponseEntity<String> uploadPageImage(@ApiParam(value = "", required=true, allowableValues="ASHKENAZ, SFARAD, TEMAN, MEGILA_TEMAN") @RequestParam(value="nosach", required=true)  String nosach, @ApiParam(value = "Page Serial Number (1...)", required=true) @RequestParam(value="psn", required=true)  Integer psn, @ApiParam(value = "", defaultValue="false") @RequestParam(value="debug", required=false)  Boolean debug, @ApiParam(value = "", defaultValue="false") @RequestParam(value="classify", required=false)  Boolean classify, @ApiParam(value = "", defaultValue="false") @RequestParam(value="removeTags", required=false)  Boolean removeTags, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageWidth", required=false)  Integer imageWidth, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageHeight", required=false)  Integer imageHeight, @ApiParam(value = "Black-White Threshold of grayscale image") @RequestParam(value="threshold", required=false)  Integer threshold, @ApiParam(value = "Width Of Tag On a Letter") @RequestParam(value="tagWidth", required=false)  Integer tagWidth, @ApiParam(value = "common area factor between 2 parts of lettter") @RequestParam(value="commonFactor", required=false)  Float commonFactor, @ApiParam(value = "min value for correct chance. default 0.1 (10%)") @RequestParam(value="minCorrectChance", required=false)  Float minCorrectChance, @ApiParam(value = "Max Size of Dirty In Pixels. default 100. (600 DPI)") @RequestParam(value="dirtySize", required=false)  Integer dirtySize, @ApiParam(value = "file detail") @Valid @RequestPart("file") MultipartFile image, @ApiParam(value = "file detail") @Valid @RequestPart("file") MultipartFile zip) {
        /*if (classify==null) {
            classify=Boolean.FALSE;
        } else {
            if (classify==Boolean.TRUE) {
                userProfileHolder.setDoClassify(true);
            }
        }*/
        if (removeTags==null) {
            userProfileHolder.setToRemoveTags(false);
        } else {
            if (removeTags==Boolean.TRUE) {
                userProfileHolder.setToRemoveTags(true);
            }
        }
        if (debug==Boolean.TRUE) {
            userProfileHolder.setDebug(true);
        } else {
            userProfileHolder.setDebug(false);
        }

        if (imageWidth!=null) {
            userProfileHolder.setAverageOfLetterWidth(imageWidth);
        }
        if (imageHeight!=null) {
            userProfileHolder.setMaxOfLetterHeight(imageHeight);
        }
        if (tagWidth!=null) {
            userProfileHolder.setTagWidth(tagWidth);
        }
        if (commonFactor!=null) {
            userProfileHolder.setCommonFactor(commonFactor);
        }
        if (minCorrectChance!=null) {
            userProfileHolder.setMinCorrectChance(minCorrectChance);
        }
        if (dirtySize!=null) {
            userProfileHolder.setDirtySize(dirtySize);
        }
        logger.info(String.format("User: %s, NOSHACH: %s, Page#%d",securityManager.getUserName(), nosach,psn));
        try {
            NosachType nosachType = NosachType.valueOf(nosach);
        } catch (IllegalArgumentException e) {
            logger.error("Illegal NOSACH Type!");
            return ResponseEntity.badRequest().build();
        }
        if (zip==null && image==null) {
            return ResponseEntity.badRequest().build();
        }
        if (image!=null) {
            byte[] imageBytes = null;
            try {
                imageBytes = image.getBytes();
            } catch (IOException e) {
                logger.error("Can't parse image!");
                return ResponseEntity.badRequest().build();
            }
            ImageProcessingRequest request=new ImageProcessingRequest(userProfileHolder.getUserProfile(), NosachType.valueOf(nosach),imageBytes, psn,threshold);
            imageProcessingConnector.publish(request);
            toraService.updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_LOADED_PRE_PROCESSED));
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }
}
