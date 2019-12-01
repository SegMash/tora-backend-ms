package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;

/**
 * Created by SEGEVM on 7/7/2019.
 */
public class PageData {
    HumashType humashType;
    PerekType perekType;
    PasukType pasukType;
    int wordIndex;
    int numOfLines;

    public PageData(HumashType humashType, PerekType perekType, PasukType pasukType, int wordIndex, int numOfLines) {
        this.humashType = humashType;
        this.perekType = perekType;
        this.pasukType = pasukType;
        this.wordIndex = wordIndex;
        this.numOfLines = numOfLines;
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
}
