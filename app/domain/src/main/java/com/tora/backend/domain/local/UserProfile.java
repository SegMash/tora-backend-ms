package com.tora.backend.domain.local;

import com.tora.backend.domain.model.enums.NosachType;

import java.util.List;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class UserProfile implements Cloneable{
    NosachType nosachType;
    long numOfLines;
    int minSpaceBetweenWords;
    int extraWrittenOnSpaceSize;
    int imageThreshold;
    List<Float> angleOfImageList;
    int averageOfLetterWidth=0;
    int maxOfLetterHeight;
    int tagWidth;
    float commonFactor;
    int spaceBetweenLines;
    int maxHeightSubLetter=63;
    boolean toRemoveTags=false;
    boolean debug=false;
    //boolean doClassify=false;
    int dirtySize=100;
    float minCorrectChance=0;

    public UserProfile() {
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return super.clone();
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "nosachType=" + nosachType +
                ", numOfLines=" + numOfLines +
                ", minSpaceBetweenWords=" + minSpaceBetweenWords +
                ", extraWrittenOnSpaceSize=" + extraWrittenOnSpaceSize +
                ", imageThreshold=" + imageThreshold +
                ", angleOfImageList=" + angleOfImageList +
                ", averageOfLetterWidth=" + averageOfLetterWidth +
                ", maxOfLetterHeight=" + maxOfLetterHeight +
                ", tagWidth=" + tagWidth +
                ", commonFactor=" + commonFactor +
                ", spaceBetweenLines=" + spaceBetweenLines +
                ", maxHeightSubLetter=" + maxHeightSubLetter +
                ", toRemoveTags=" + toRemoveTags +
                ", debug=" + debug +
                //", doClassify=" + doClassify +
                ", minCorrectChance=" + minCorrectChance +
                '}';
    }

    long getNumOfLines() {
        return numOfLines;
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
    }

    public int getMinSpaceBetweenWords() {
        return minSpaceBetweenWords;
    }

    void setMinSpaceBetweenWords(int minSpaceBetweenWords) {
        this.minSpaceBetweenWords = minSpaceBetweenWords;
    }

    public int getExtraWrittenOnSpaceSize() {
        return extraWrittenOnSpaceSize;
    }

    void setExtraWrittenOnSpaceSize(int extraWrittenOnSpaceSize) {
        this.extraWrittenOnSpaceSize = extraWrittenOnSpaceSize;
    }

    void setNumOfLines(long numOfLines) {
        this.numOfLines = numOfLines;
    }

    public int getImageThreshold() {
        return imageThreshold;
    }

    void setImageThreshold(int imageThreshold) {
        this.imageThreshold = imageThreshold;
    }

    public List<Float> getAngleOfImageList() {
        return angleOfImageList;
    }

    void setAngleOfImageList(List<Float> angleOfImageList) {
        this.angleOfImageList = angleOfImageList;
    }

    public boolean isDebug() {
        return debug;
    }

    void setDebug(boolean debug) {
        this.debug = debug;
    }

    public int getAverageOfLetterWidth() {
        return averageOfLetterWidth;
    }

    void setAverageOfLetterWidth(int averageOfLetterWidth) {
        this.averageOfLetterWidth = averageOfLetterWidth;
    }

    public int getMaxOfLetterHeight() {
        return maxOfLetterHeight;
    }

    void setMaxOfLetterHeight(int maxOfLetterHeight) {
        this.maxOfLetterHeight = maxOfLetterHeight;
    }

    public int getTagWidth() {
        return tagWidth;
    }

    void setTagWidth(int tagWidth) {
        this.tagWidth=tagWidth;
    }

    public float getCommonFactor() {
        return commonFactor;
    }

    void setCommonFactor(float commonFactor) {
        this.commonFactor = commonFactor;
    }

    public int getSpaceBetweenLines() {
        return spaceBetweenLines;
    }

    void setSpaceBetweenLines(int spaceBetweenLines) {
        this.spaceBetweenLines = spaceBetweenLines;
    }

    public boolean isToRemoveTags() {
        return toRemoveTags;
    }

    void setToRemoveTags(boolean toRemoveTags) {
        this.toRemoveTags = toRemoveTags;
    }

    public int getMaxHeightSubLetter() {
        return maxHeightSubLetter;
    }

    void setMaxHeightSubLetter(int maxHeightSubLetter) {
        this.maxHeightSubLetter = maxHeightSubLetter;
    }

    /*public boolean isDoClassify() {
        return doClassify;
    }

    void setDoClassify(boolean doClassify) {
        this.doClassify = doClassify;
    }*/

    public int getDirtySize() {
        return dirtySize;
    }

    void setDirtySize(int dirtySize) {
        this.dirtySize = dirtySize;
    }

    public float getMinCorrectChance() {
        return minCorrectChance;
    }

    void setMinCorrectChance(float minCorrectChance) {
        this.minCorrectChance = minCorrectChance;
    }
}