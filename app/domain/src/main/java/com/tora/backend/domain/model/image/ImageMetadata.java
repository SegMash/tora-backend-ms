package com.tora.backend.domain.model.image;

import com.tora.backend.domain.model.PageData;
import com.tora.backend.domain.model.enums.NosachType;

/**
 * Created by SEGEVM on 1/16/2020.
 */
public class ImageMetadata {
    private int psn;
    private NosachType nosachType;
    private int avgLetterWidth;
    private int maxLetterHeight;
    private int threshold;
    private int numOfExpectedLetters;
    private int numOfFetchLetters;
    private PageData pageData=null;

    public ImageMetadata(int psn) {
        this.psn = psn;
    }

    public ImageMetadata(NosachType nosachType, int psn) {
        this.nosachType = nosachType;
        this.psn = psn;
    }

    public ImageMetadata(int psn, NosachType nosachType, int avgLetterWidth, int maxLetterHeight) {
        this(psn,nosachType,avgLetterWidth,maxLetterHeight,0,0,0);
    }

    public ImageMetadata(int psn, NosachType nosachType, int avgLetterWidth, int maxLetterHeight, int threshold, int numOfExpectedLetters, int numOfFetchLetters, PageData pageData) {
        this(psn,nosachType,avgLetterWidth,maxLetterHeight,threshold,numOfExpectedLetters,numOfFetchLetters);
        this.pageData=pageData;
    }

    public ImageMetadata(int psn, NosachType nosachType, int avgLetterWidth, int maxLetterHeight, int threshold, int numOfExpectedLetters, int numOfFetchLetters) {
        this.psn = psn;
        this.nosachType = nosachType;
        this.avgLetterWidth = avgLetterWidth;
        this.maxLetterHeight = maxLetterHeight;
        this.threshold = threshold;
        this.numOfExpectedLetters = numOfExpectedLetters;
        this.numOfFetchLetters = numOfFetchLetters;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    public void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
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

    public PageData getPageData() {
        return pageData;
    }

    public void setPageData(PageData pageData) {
        this.pageData = pageData;
    }
}
