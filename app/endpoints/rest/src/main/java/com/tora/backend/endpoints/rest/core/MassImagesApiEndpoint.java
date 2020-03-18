package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.FineTuningConnector;
import com.tora.backend.connectors.amqp.api.ImageProcessingConnector;
import com.tora.backend.domain.local.UserProfile;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.FineTuningRequest;
import com.tora.backend.domain.messaging.ImageProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.endpoints.rest.ImageBackgroundHelper;
import com.tora.backend.endpoints.rest.api.interfaces.MassImagesApi;
import com.tora.backend.endpoints.rest.api.model.FineThresholdTuningRequest;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.List;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class MassImagesApiEndpoint implements MassImagesApi {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserProfileHolder userProfileHolder;
    private final ImageBackgroundHelper imageBackgroundHelper;
    private final ToraService toraService;
    private final SecurityManagerInt securityManager;
    private final ImageProcessingConnector imageProcessingConnector;
    private final FineTuningConnector fineTuningConnector;

    @Autowired
    public MassImagesApiEndpoint(final ToraService toraService,
                                 final ImageBackgroundHelper imageBackgroundHelper,
                                 final UserProfileHolder userProfileHolder,
                                 final SecurityManagerInt securityManager,
                                 final ImageProcessingConnector imageProcessingConnector,
                                 final FineTuningConnector fineTuningConnector) {
        this.toraService = toraService;
        this.imageBackgroundHelper = imageBackgroundHelper;
        this.userProfileHolder=userProfileHolder;
        this.securityManager=securityManager;
        this.imageProcessingConnector=imageProcessingConnector;
        this.fineTuningConnector=fineTuningConnector;
    }


    @Override
    public ResponseEntity<String> fineTuningThreshold(@ApiParam(value = "" ,required=true )  @Valid @RequestBody FineThresholdTuningRequest fineThresholdTuningRequest) {
        //if autoSelect is false and pages empty - throw BAD Request
        if (fineThresholdTuningRequest.isRemoveTags()==null) {
            userProfileHolder.setToRemoveTags(false);
        } else {
            if (fineThresholdTuningRequest.isRemoveTags()==Boolean.TRUE) {
                userProfileHolder.setToRemoveTags(true);
            }
        }
        userProfileHolder.setCommonFactor(fineThresholdTuningRequest.getCommonFactor());
        if (fineThresholdTuningRequest.getImageWidth()!=null) {
            userProfileHolder.setAverageOfLetterWidth(fineThresholdTuningRequest.getImageWidth());
        }
        if (fineThresholdTuningRequest.getImageHeight()!=null) {
            userProfileHolder.setMaxOfLetterHeight(fineThresholdTuningRequest.getImageHeight());
        }
        if (fineThresholdTuningRequest.getDirtySize()!=null) {
            userProfileHolder.setDirtySize(fineThresholdTuningRequest.getDirtySize());
        }
        if (CommonMethods.isEmpty(fineThresholdTuningRequest.getPages()) && Boolean.FALSE.equals(fineThresholdTuningRequest.isAutoSelectBadPages())) {
            logger.error("Missing Pages Selector In Request!");
            return ResponseEntity.badRequest().build();
        }
        List<Integer> pages;
        if (Boolean.TRUE.equals(fineThresholdTuningRequest.isAutoSelectBadPages())) {
            pages=toraService.getBadPages();
        } else {
            pages=fineThresholdTuningRequest.getPages();
        }
        for (int psn : pages) {
            logger.info(String.format("Send Fine Tuning Message Page: %d",psn));
            FineTuningRequest fineTuningRequest= RestMappers.mapFineThresholdTuningRequestToFineTuningRequest(userProfileHolder.getUserProfile(),psn,fineThresholdTuningRequest);
            toraService.updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_PRE_FINE_THRESHOLD_TUNING));
            fineTuningConnector.publish(fineTuningRequest);
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<String> uploadZip(@ApiParam(value = "", required=true, allowableValues="ASHKENAZ, SFARAD, TEMAN, MEGILA_TEMAN") @RequestParam(value="nosach", required=true)  String nosach, @ApiParam(value = "Process Id to check later") @RequestParam(value="processId", required=false)  Integer processId, @ApiParam(value = "", defaultValue="false") @RequestParam(value="debug", required=false)  Boolean debug, @ApiParam(value = "", defaultValue="false") @RequestParam(value="classify", required=false)  Boolean classify, @ApiParam(value = "", defaultValue="false") @RequestParam(value="removeTags", required=false)  Boolean removeTags, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageWidth", required=false)  Integer imageWidth, @ApiParam(value = "Average Size of a letter") @RequestParam(value="imageHeight", required=false)  Integer imageHeight, @ApiParam(value = "Black-White Threshold of grayscale image") @RequestParam(value="threshold", required=false)  Integer threshold, @ApiParam(value = "common area factor between 2 parts of lettter") @RequestParam(value="commonFactor", required=false)  Float commonFactor, @ApiParam(value = "min value for correct chance. default 0.1 (10%)") @RequestParam(value="minCorrectChance", required=false)  Float minCorrectChance, @ApiParam(value = "Max Size of Dirty In Pixels. default 100. (600 DPI)") @RequestParam(value="dirtySize", required=false)  Integer dirtySize, @ApiParam(value = "file detail") @Valid @RequestPart("file") MultipartFile zip) {
        if (removeTags==null) {
            userProfileHolder.setToRemoveTags(false);
        } else {
            if (removeTags==Boolean.TRUE) {
                userProfileHolder.setToRemoveTags(true);
            }
        }
        //final boolean doClassify=classify;
        if (debug==Boolean.TRUE) {
            userProfileHolder.setDebug(true);
        } else {
            userProfileHolder.setDebug(false);
        }
        if (commonFactor!=null) {
            userProfileHolder.setCommonFactor(commonFactor);
        }
        if (minCorrectChance!=null) {
            userProfileHolder.setMinCorrectChance(minCorrectChance);
        }
        if (imageWidth!=null) {
            userProfileHolder.setAverageOfLetterWidth(imageWidth);
        }
        if (imageHeight!=null) {
            userProfileHolder.setMaxOfLetterHeight(imageHeight);
        }
        if (dirtySize!=null) {
            userProfileHolder.setDirtySize(dirtySize);
        }
        if (zip!=null) {
            final UserProfile userProfile=userProfileHolder.getUserProfile();
            File zipTemp;
            try {
                zipTemp = File.createTempFile(UUID.randomUUID().toString(), "temp");
                FileOutputStream o = new FileOutputStream(zipTemp);
                IOUtils.copy(zip.getInputStream(), o);
                o.close();
                ZipFile zipFile = new ZipFile(zipTemp);
                Enumeration<? extends ZipEntry> entries = zipFile.entries();
                while(entries.hasMoreElements()){
                    ZipEntry entry = entries.nextElement();
                    logger.info(entry.getName());
                    String name=entry.getName();
                    int psn=Integer.parseInt(name.substring(0,name.indexOf(".")));
                    toraService.updateActionStatus(new StatusUpdateRequest(
                            psn,
                            ImageStatusEnum.PAGE_LOADED_PRE_PROCESSED));
                    ByteArrayOutputStream bos = new ByteArrayOutputStream();
                    IOUtils.copy(zipFile.getInputStream(entry), bos);
                    ImageProcessingRequest imageProcessingRequest=new ImageProcessingRequest(userProfile, NosachType.valueOf(nosach),bos.toByteArray(),psn,threshold);
                    imageProcessingConnector.publish(imageProcessingRequest);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }
}
