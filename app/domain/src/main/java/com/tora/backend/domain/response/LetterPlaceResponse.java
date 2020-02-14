package com.tora.backend.domain.response;

import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;

import java.io.Serializable;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public class LetterPlaceResponse implements Serializable{
    int letterIdxInPage;
    int letterIdxInPasuk;
    int letterIdxInWord;
    int countLetters=1;
    HumashType humashType;
    PerekType perekType;
    PasukType pasukType;
    String text;
    //Later
    int wordIndexInPasuk;

    public LetterPlaceResponse(int letterIdxInPage, int letterIdxInPasuk, int letterIdxInWord, HumashType humashType, PerekType perekType, PasukType pasukType, String text) {
        this.letterIdxInPage = letterIdxInPage;
        this.letterIdxInPasuk = letterIdxInPasuk;
        this.letterIdxInWord = letterIdxInWord;
        this.humashType = humashType;
        this.perekType = perekType;
        this.pasukType = pasukType;
        this.text = text;
    }

    public int getLetterIdxInPage() {
        return letterIdxInPage;
    }

    public void setLetterIdxInPage(int letterIdxInPage) {
        this.letterIdxInPage = letterIdxInPage;
    }

    public int getLetterIdxInPasuk() {
        return letterIdxInPasuk;
    }

    public void setLetterIdxInPasuk(int letterIdxInPasuk) {
        this.letterIdxInPasuk = letterIdxInPasuk;
    }

    public int getLetterIdxInWord() {
        return letterIdxInWord;
    }

    public void setLetterIdxInWord(int letterIdxInWord) {
        this.letterIdxInWord = letterIdxInWord;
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

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public int getCountLetters() {
        return countLetters;
    }

    public void setCountLetters(int countLetters) {
        this.countLetters = countLetters;
    }

    public int getWordIndexInPasuk() {
        return wordIndexInPasuk;
    }

    public void setWordIndexInPasuk(int wordIndexInPasuk) {
        this.wordIndexInPasuk = wordIndexInPasuk;
    }
}
