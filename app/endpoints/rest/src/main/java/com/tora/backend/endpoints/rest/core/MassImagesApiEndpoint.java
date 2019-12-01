package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.endpoints.rest.ImageBackgroundHelper;
import com.tora.backend.endpoints.rest.api.interfaces.MassImagesApiDelegate;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@Service
public class MassImagesApiEndpoint implements MassImagesApiDelegate {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    private final UserProfileHolder userProfileHolder;
    private final ImageBackgroundHelper imageBackgroundHelper;
    private final ToraService toraService;
    private final SecurityManagerInt securityManager;

    @Autowired
    public MassImagesApiEndpoint(final ToraService toraService,
                                 final ImageBackgroundHelper imageBackgroundHelper,
                                 final UserProfileHolder userProfileHolder,
                                 final SecurityManagerInt securityManager) {
        this.toraService = toraService;
        this.imageBackgroundHelper = imageBackgroundHelper;
        this.userProfileHolder=userProfileHolder;
        this.securityManager=securityManager;
    }


    @Override
    public ResponseEntity<UploadViewCollection> getStatus(String processId) {
        float f;
        while (true) {
            f=imageBackgroundHelper.getStatusOfAll(processId);
            logger.info("Process Status: "+f);
            if (f==1) {
                break;
            }
            try {
                Thread.sleep(10000);
            } catch (InterruptedException e) {
            }
        }
        return new ResponseEntity<UploadViewCollection>(imageBackgroundHelper.getAllResponse(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UploadViewCollection> uploadZip(String nosach, Integer processId, Boolean debug, Boolean classify, Integer imageWidth, Integer imageHeight, Integer threshold, Float commonFactor, Integer dirtySize, MultipartFile zip) {
        if (classify==null) {
            classify=Boolean.FALSE;
            userProfileHolder.setDoClassify(false);
        } else {
            if (classify==Boolean.TRUE) {
                userProfileHolder.setDoClassify(true);
            }
        }
        final boolean doClassify=classify;
        if (debug==Boolean.TRUE) {
            userProfileHolder.setDebug(true);
        } else {
            userProfileHolder.setDebug(false);
        }
        if (commonFactor!=null) {
            userProfileHolder.setCommonFactor(commonFactor);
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
        UploadViewCollection uploadViewCollection = new UploadViewCollection();
        if (zip!=null) {
            final String userName=securityManager.getUserName();
            final UserProfileHolder.UserProfile userProfile=userProfileHolder.getUserProfile();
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
                    BufferedImage pageImage = ImageIO.read(zipFile.getInputStream(entry));
                    Callable<UploadViewResponse> callableTask = () -> {
                        securityManager.setUserName(userName);
                        userProfileHolder.setUserProfile((UserProfileHolder.UserProfile)userProfile.clone());
                        UploadResponse uploadResponse = toraService.uploadImage(NosachType.valueOf(nosach), pageImage, psn, threshold, doClassify);
                        UploadViewResponse uploadViewResponse = RestMappers.mapUploadResponseToUploadViewResponse(uploadResponse);
                        uploadViewResponse.setImageWidth(userProfileHolder.getUserProfile().getAverageOfLetterWidth());
                        uploadViewResponse.setImageHeight(userProfileHolder.getUserProfile().getMaxOfLetterHeight());
                        return uploadViewResponse;
                    };
                    imageBackgroundHelper.submitCallable(""+psn,callableTask);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return new ResponseEntity<UploadViewCollection>(uploadViewCollection, HttpStatus.OK);
    }

}
