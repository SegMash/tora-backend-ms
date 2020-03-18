package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;

/**
 * Created by SEGEVM on 7/7/2019.
 */
public class PageData {
    private HumashType humashType;
    private PerekType perekType;
    private PasukType pasukType;
    private int wordIndex;
    private int numOfLines;
    private int numOfLetters;
    private int firstLineSize;

    public PageData() {}

    public PageData(HumashType humashType, PerekType perekType, PasukType pasukType, int wordIndex, int numOfLines, int firstLineSize) {
        this.humashType = humashType;
        this.perekType = perekType;
        this.pasukType = pasukType;
        this.wordIndex = wordIndex;
        this.numOfLines = numOfLines;
        this.firstLineSize = firstLineSize;
    }

    public HumashType getHumashType() {
        return humashType;
    }

    public void setHumashType(HumashType humashType) {
        this.humashType = humashType;
    }

    public PerekType getPerekType() {
        return perekType;
    }

    public void setPerekType(PerekType perekType) {
        this.perekType = perekType;
    }

    public PasukType getPasukType() {
        return pasukType;
    }

    public void setPasukType(PasukType pasukType) {
        this.pasukType = pasukType;
    }

    public int getWordIndex() {
        return wordIndex;
    }

    public void setWordIndex(int wordIndex) {
        this.wordIndex = wordIndex;
    }

    public int getNumOfLines() {
        return numOfLines;
    }

    public void setNumOfLines(int numOfLines) {
        this.numOfLines = numOfLines;
    }

    public int getFirstLineSize() {
        return firstLineSize;
    }

    public void setFirstLineSize(int firstLineSize) {
        this.firstLineSize = firstLineSize;
    }

    public int getNumOfLetters() {
        return numOfLetters;
    }

    public void setNumOfLetters(int numOfLetters) {
        this.numOfLetters = numOfLetters;
    }
}

