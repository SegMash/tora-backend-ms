package com.tora.backend.endpoints.rest.core;

import com.tora.backend.connectors.amqp.api.ImageProcessingConnector;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ImageProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.endpoints.rest.api.interfaces.ImagesApi;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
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
import java.awt.image.BufferedImage;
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

    @Autowired
    public ImageApiEndpoint(final ToraService toraService,final UserProfileHolder userProfileHolder,final ImageProcessingConnector imageProcessingConnector) {
        this.toraService = toraService;
        this.userProfileHolder=userProfileHolder;
        this.imageProcessingConnector = imageProcessingConnector;
    }

    @Override
    public ResponseEntity<UploadViewCollection> uploadPageImage(@ApiParam(value = "", required=true, allowableValues="ASHKENAZ, SFARAD, TEMAN, MEGILA_TEMAN") @RequestParam(value="nosach", required=true)  String nosach, @ApiParam(value = "Page Serial Number (1...)", required=true) @RequestParam(value="psn", required=true)  Integer psn, @ApiParam(value = "", defaultValue="false") @RequestParam(value="debug", required=false)  Boolean debug, @ApiParam(value = "", defaultValue="false") @RequestParam(value="classify", required=false)  Boolean classify, @ApiParam(value = "", defaultValue="false") @RequestParam(value="removeTags", required=false)  Boolean removeTags, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageWidth", required=false)  Integer imageWidth, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageHeight", required=false)  Integer imageHeight, @ApiParam(value = "Black-White Threshold of grayscale image") @RequestParam(value="threshold", required=false)  Integer threshold, @ApiParam(value = "Width Of Tag On a Letter") @RequestParam(value="tagWidth", required=false)  Integer tagWidth, @ApiParam(value = "common area factor between 2 parts of lettter") @RequestParam(value="commonFactor", required=false)  Float commonFactor, @ApiParam(value = "Max Size of Dirty In Pixels. default 100. (600 DPI)") @RequestParam(value="dirtySize", required=false)  Integer dirtySize, @ApiParam(value = "file detail") @Valid @RequestPart("file") MultipartFile image, @ApiParam(value = "file detail") @Valid @RequestPart("file") MultipartFile zip) {
        if (classify==null) {
            classify=Boolean.FALSE;
        } else {
            if (classify==Boolean.TRUE) {
                userProfileHolder.setDoClassify(true);
            }
        }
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
        if (dirtySize!=null) {
            userProfileHolder.setDirtySize(dirtySize);
        }
        logger.info(String.format("NOSHACH: %s, Page#%d",nosach,psn));
        try {
            NosachType nosachType = NosachType.valueOf(nosach);
        } catch (IllegalArgumentException e) {
            logger.error("Illegal NOSACH Type!");
            return ResponseEntity.badRequest().build();
        }
        BufferedImage pageImage=null;
        if (zip==null && image==null) {
            return ResponseEntity.badRequest().build();
        }
        UploadViewCollection uploadViewCollection = new UploadViewCollection();
        if (image!=null) {
            /*try {
                ByteArrayInputStream bis=new ByteArrayInputStream()
                pageImage = ImageIO.read(new ByteArrayInputStream(image.getBytes()));
            } catch (IOException e) {
                logger.error("Can't parse image!");
                return ResponseEntity.badRequest().build();
            }*/
            byte[] imageBytes = null;
            try {
                imageBytes = image.getBytes();
            } catch (IOException e) {
                logger.error("Can't parse image!");
                return ResponseEntity.badRequest().build();
            }
            ImageProcessingRequest request=new ImageProcessingRequest(userProfileHolder.getUserProfile(), NosachType.valueOf(nosach),imageBytes, psn,threshold,classify);
            imageProcessingConnector.publish(request);
            toraService.publishStatus(new StatusUpdateRequest(NosachType.valueOf(nosach),psn, 0, 0, ImageStatusEnum.PAGE_LOADED_PRE_PROCESSED));

            /*UploadResponse uploadResponse = toraService.uploadImage(NosachType.valueOf(nosach), pageImage, psn, threshold, classify);
            if (uploadResponse.getListOfLetters() == null) {
                return ResponseEntity.badRequest().build();
            }
            UploadViewResponse uploadViewResponse = RestMappers.mapUploadResponseToUploadViewResponse(uploadResponse);
            uploadViewResponse.setImageWidth(userProfileHolder.getUserProfile().getAverageOfLetterWidth());
            uploadViewResponse.setImageHeight(userProfileHolder.getUserProfile().getMaxOfLetterHeight());
            uploadViewCollection.add(uploadViewResponse);*/
        }
        return new ResponseEntity<UploadViewCollection>(uploadViewCollection, HttpStatus.OK);
    }
}
