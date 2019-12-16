package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.ResponseLetterReasonEnum;
import com.tora.backend.domain.model.image.objects.Grid;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Created by SEGEVM on 10/30/2019.
 */
public class LetterIndication implements Serializable{
    private String uuid;
    private ResponseLetterReasonEnum reasonEnum;
    transient private Grid secondaryGrid;
    private List<ComparableImageData> comparableImageDataList;
    private int startX;
    private int endX;
    private int startY;
    private int endY;
    int[] letters;
    float commonPercent=0;
    int minDistanceOfLetters=0;
    //boolean showOnlyOnFailedLetter=true;
    boolean hideByDefault=false;

    public LetterIndication() {}
    public LetterIndication(ResponseLetterReasonEnum reasonEnum, int startX, int endX, int startY, int endY, int[] letters) {
        this.uuid = UUID.randomUUID().toString();
        this.reasonEnum = reasonEnum;
        this.startX = startX;
        this.endX = endX;
        this.startY = startY;
        this.endY = endY;
        this.letters = getLetterList(letters);
    }

    public ResponseLetterReasonEnum getReasonEnum() {
        return reasonEnum;
    }

    public void setReasonEnum(ResponseLetterReasonEnum reasonEnum) {
        this.reasonEnum = reasonEnum;
    }

    public int getStartX() {
        return startX;
    }

    public void setStartX(int startX) {
        this.startX = startX;
    }

    public int getEndX() {
        return endX;
    }

    public void setEndX(int endX) {
        this.endX = endX;
    }

    public int getStartY() {
        return startY;
    }

    public void setStartY(int startY) {
        this.startY = startY;
    }

    public int getEndY() {
        return endY;
    }

    public void setEndY(int endY) {
        this.endY = endY;
    }

    public Grid getSecondaryGrid() {
        return secondaryGrid;
    }

    public void setSecondaryGrid(Grid secondaryGrid) {
        this.secondaryGrid = secondaryGrid;
    }

    public List<ComparableImageData> getComparableImageDataList() {
        return comparableImageDataList;
    }

    public void setComparableImageDataList(List<ComparableImageData> comparableImageDataList) {
        this.comparableImageDataList = comparableImageDataList;
    }

    public int[] getLetters() {
        return letters;
    }

    public void setLetters(int[] letters) {
        this.letters = letters;
    }

    public void addComparableImageData(ComparableImageData comparableImageData) {
        if (comparableImageDataList==null) {
            comparableImageDataList=new ArrayList<>();
        }
        comparableImageDataList.add(comparableImageData);
    }

    /*public boolean isShowOnlyOnFailedLetter() {
        return showOnlyOnFailedLetter;
    }

    public void setShowOnlyOnFailedLetter(boolean showOnlyOnFailedLetter) {
        this.showOnlyOnFailedLetter = showOnlyOnFailedLetter;
    }*/

    public boolean isHideByDefault() {
        return hideByDefault;
    }

    public void setHideByDefault(boolean hideByDefault) {
        this.hideByDefault = hideByDefault;
    }

    public float getCommonPercent() {
        return commonPercent;
    }

    public void setCommonPercent(float commonPercent) {
        this.commonPercent = commonPercent;
    }

    public int getMinDistanceOfLetters() {
        return minDistanceOfLetters;
    }

    public void setMinDistanceOfLetters(int minDistanceOfLetters) {
        this.minDistanceOfLetters = minDistanceOfLetters;
    }

    private int[] getLetterList(int[] letterNumbers) {
        List<Integer> lettersList=new ArrayList<>();
        int max=Integer.MIN_VALUE;
        int min=Integer.MAX_VALUE;
        for (int letterNumber : letterNumbers) {
            if (max<letterNumber) {
                max=letterNumber;
            }
            if (min>letterNumber) {
                min=letterNumber;
            }

        }
        int num=1;
        for (int letterNumber=min;letterNumber<=max;letterNumber++) {
            lettersList.add(letterNumber);
        }
        return lettersList.stream().mapToInt(i -> i).toArray();
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}
