package com.tora.backend.domain.messaging;

import com.tora.backend.domain.local.UserProfile;
import com.tora.backend.domain.model.enums.NosachType;

import java.io.Serializable;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class ImageProcessingRequest implements Serializable{
    private NosachType nosachType;
    //private String imageString;
    private byte[] imageBytes;
    private int psn;
    private Integer threshold;
    private boolean doClassify;
    private UserProfile userProfile;


    public ImageProcessingRequest() {}

    public ImageProcessingRequest(UserProfile userProfile, NosachType nosachType, byte[] imageBytes, int psn, Integer threshold, boolean doClassify) {
        this.userProfile = userProfile;
        this.nosachType = nosachType;
        this.psn = psn;
        this.threshold = threshold;
        this.doClassify = doClassify;
        this.imageBytes = imageBytes;
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    public void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public Integer getThreshold() {
        return threshold;
    }

    public void setThreshold(Integer threshold) {
        this.threshold = threshold;
    }

    public boolean isDoClassify() {
        return doClassify;
    }

    public void setDoClassify(boolean doClassify) {
        this.doClassify = doClassify;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public void setImageBytes(byte[] imageBytes) {
        this.imageBytes = imageBytes;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }


}
