package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.endpoints.rest.api.interfaces.ImagesApiDelegate;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.services.api.ToraService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@Service
public class ImageApiEndpoint implements ImagesApiDelegate {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserProfileHolder userProfileHolder;

    private final ToraService toraService;

    @Autowired
    public ImageApiEndpoint(final ToraService toraService,final UserProfileHolder userProfileHolder) {
        this.toraService = toraService;
        this.userProfileHolder=userProfileHolder;
    }

    @Override
    public ResponseEntity<UploadViewCollection> uploadPageImage(String nosach, Integer psn, Boolean debug, Boolean classify, Integer imageWidth, Integer imageHeight, Integer threshold, Integer tagWidth, Float commonFactor, Integer dirtySize, MultipartFile image, MultipartFile zip) {
        if (classify==null) {
            classify=Boolean.FALSE;
        } else {
            if (classify==Boolean.TRUE) {
                userProfileHolder.setDoClassify(true);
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
            try {
                pageImage = ImageIO.read(new ByteArrayInputStream(image.getBytes()));
            } catch (IOException e) {
                logger.error("Can't parse image!");
                return ResponseEntity.badRequest().build();
            }
            UploadResponse uploadResponse = toraService.uploadImage(NosachType.valueOf(nosach), pageImage, psn, threshold, classify);
            if (uploadResponse.getListOfLetters() == null) {
                return ResponseEntity.badRequest().build();
            }
            UploadViewResponse uploadViewResponse = RestMappers.mapUploadResponseToUploadViewResponse(uploadResponse);
            uploadViewResponse.setImageWidth(userProfileHolder.getUserProfile().getAverageOfLetterWidth());
            uploadViewResponse.setImageHeight(userProfileHolder.getUserProfile().getMaxOfLetterHeight());
            uploadViewCollection.add(uploadViewResponse);
        }
        return new ResponseEntity<UploadViewCollection>(uploadViewCollection, HttpStatus.OK);
    }
}
