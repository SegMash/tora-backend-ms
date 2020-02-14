package com.tora.backend.domain.messaging;

import com.tora.backend.domain.local.UserProfile;
import com.tora.backend.domain.model.ComparableImageData;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class ClassifyProcessingRequest implements Serializable{

    private UserProfile userProfile;
    private int psn;
    private List<ComparableImageData> comparableImageDataList;
    private byte[] imageBytes;
    private int part;

    public ClassifyProcessingRequest() {}

    public ClassifyProcessingRequest(UserProfile userProfile, int psn, List<ComparableImageData> comparableImageDataList, byte[] imageBytes,int part) {
        this.userProfile=userProfile;
        this.psn = psn;
        this.comparableImageDataList = comparableImageDataList;
        this.imageBytes = imageBytes;
        this.part = part;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public List<ComparableImageData> getComparableImageDataList() {
        return comparableImageDataList;
    }

    public void setComparableImageDataList(List<ComparableImageData> comparableImageDataList) {
        this.comparableImageDataList = comparableImageDataList;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public int getPart() {
        return part;
    }
}
