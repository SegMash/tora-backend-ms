package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.enums.NosachType;

import java.io.Serializable;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class StatusUpdateRequest implements Serializable{
    private NosachType nosachType;
    private int psn;
    private int avgLetterWidth;
    private int maxLetterHeight;
    private ImageStatusEnum imageStatusEnum;
    private int threshold;
    private int numOfExpectedLetters;
    private int numOfFetchLetters;


    public StatusUpdateRequest() {}

    public StatusUpdateRequest(NosachType nosachType, int psn, int avgLetterWidth, int maxLetterHeight, ImageStatusEnum imageStatusEnum) {
        this(nosachType,psn,avgLetterWidth,maxLetterHeight,imageStatusEnum,0,0,0);
    }
    public StatusUpdateRequest(NosachType nosachType, int psn, int avgLetterWidth, int maxLetterHeight, ImageStatusEnum imageStatusEnum, int threshold, int numOfExpectedLetters, int numOfFetchLetters) {
        this.nosachType = nosachType;
        this.psn = psn;
        this.avgLetterWidth = avgLetterWidth;
        this.maxLetterHeight = maxLetterHeight;
        this.imageStatusEnum = imageStatusEnum;
        this.threshold = threshold;
        this.numOfExpectedLetters = numOfExpectedLetters;
        this.numOfFetchLetters = numOfFetchLetters;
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

    public int getAvgLetterWidth() {
        return avgLetterWidth;
    }

    public void setAvgLetterWidth(int avgLetterWidth) {
        this.avgLetterWidth = avgLetterWidth;
    }

    public int getMaxLetterHeight() {
        return maxLetterHeight;
    }

    public void setMaxLetterHeight(int maxLetterHeight) {
        this.maxLetterHeight = maxLetterHeight;
    }

    public ImageStatusEnum getImageStatusEnum() {
        return imageStatusEnum;
    }

    public void setImageStatusEnum(ImageStatusEnum imageStatusEnum) {
        this.imageStatusEnum = imageStatusEnum;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public int getNumOfExpectedLetters() {
        return numOfExpectedLetters;
    }

    public void setNumOfExpectedLetters(int numOfExpectedLetters) {
        this.numOfExpectedLetters = numOfExpectedLetters;
    }

    public int getNumOfFetchLetters() {
        return numOfFetchLetters;
    }

    public void setNumOfFetchLetters(int numOfFetchLetters) {
        this.numOfFetchLetters = numOfFetchLetters;
    }
}
