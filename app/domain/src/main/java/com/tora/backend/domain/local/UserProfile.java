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
    boolean doClassify=false;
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
                ", doClassify=" + doClassify +
                ", minCorrectChance=" + minCorrectChance +
                '}';
    }

    public long getNumOfLines() {
        return numOfLines;
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    public void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
    }

    public int getMinSpaceBetweenWords() {
        return minSpaceBetweenWords;
    }

    public void setMinSpaceBetweenWords(int minSpaceBetweenWords) {
        this.minSpaceBetweenWords = minSpaceBetweenWords;
    }

    public int getExtraWrittenOnSpaceSize() {
        return extraWrittenOnSpaceSize;
    }

    public void setExtraWrittenOnSpaceSize(int extraWrittenOnSpaceSize) {
        this.extraWrittenOnSpaceSize = extraWrittenOnSpaceSize;
    }

    public void setNumOfLines(long numOfLines) {
        this.numOfLines = numOfLines;
    }

    public int getImageThreshold() {
        return imageThreshold;
    }

    public void setImageThreshold(int imageThreshold) {
        this.imageThreshold = imageThreshold;
    }

    public List<Float> getAngleOfImageList() {
        return angleOfImageList;
    }

    public void setAngleOfImageList(List<Float> angleOfImageList) {
        this.angleOfImageList = angleOfImageList;
    }

    public boolean isDebug() {
        return debug;
    }

    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    public int getAverageOfLetterWidth() {
        return averageOfLetterWidth;
    }

    public void setAverageOfLetterWidth(int averageOfLetterWidth) {
        this.averageOfLetterWidth = averageOfLetterWidth;
    }

    public int getMaxOfLetterHeight() {
        return maxOfLetterHeight;
    }

    public void setMaxOfLetterHeight(int maxOfLetterHeight) {
        this.maxOfLetterHeight = maxOfLetterHeight;
    }

    public int getTagWidth() {
        return tagWidth;
    }

    public void setTagWidth(int tagWidth) {
        this.tagWidth=tagWidth;
    }

    public float getCommonFactor() {
        return commonFactor;
    }

    public void setCommonFactor(float commonFactor) {
        this.commonFactor = commonFactor;
    }

    public int getSpaceBetweenLines() {
        return spaceBetweenLines;
    }

    public void setSpaceBetweenLines(int spaceBetweenLines) {
        this.spaceBetweenLines = spaceBetweenLines;
    }

    public boolean isToRemoveTags() {
        return toRemoveTags;
    }

    public void setToRemoveTags(boolean toRemoveTags) {
        this.toRemoveTags = toRemoveTags;
    }

    public int getMaxHeightSubLetter() {
        return maxHeightSubLetter;
    }

    public void setMaxHeightSubLetter(int maxHeightSubLetter) {
        this.maxHeightSubLetter = maxHeightSubLetter;
    }

    public boolean isDoClassify() {
        return doClassify;
    }

    public void setDoClassify(boolean doClassify) {
        this.doClassify = doClassify;
    }

    public int getDirtySize() {
        return dirtySize;
    }

    public void setDirtySize(int dirtySize) {
        this.dirtySize = dirtySize;
    }

    public float getMinCorrectChance() {
        return minCorrectChance;
    }

    public void setMinCorrectChance(float minCorrectChance) {
        this.minCorrectChance = minCorrectChance;
    }
}