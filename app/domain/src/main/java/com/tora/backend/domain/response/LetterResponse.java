package com.tora.backend.domain.response;

import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 7/22/2019.
 */
public class LetterResponse implements Serializable{
    private int psn;
    private int lineNum;
    private String imageUUID;
    private ToraCharacterType trained;
    private ToraCharacterType classified;
    private double correctChance;
    private LetterPlaceResponse letterPlaceResponse;
    private int letterIndex;
    private String responseLetterReasonText;
    private List<LetterIndication> letterIndications;
    private byte[] letterImage;
    private byte[] wordImage;

    private LetterResponse(int psn, int lineNum, String imageUUID, ToraCharacterType trained, ToraCharacterType classified, double correctChance, LetterPlaceResponse letterPlaceResponse, String responseLetterReasonText, List<LetterIndication> letterIndications, byte[] letterImage, byte[] wordImage, int letterIndex) {
        this.psn = psn;
        this.lineNum = lineNum;
        this.imageUUID = imageUUID;
        this.trained = trained;
        this.classified = classified;
        this.correctChance = correctChance;
        this.letterPlaceResponse = letterPlaceResponse;
        this.responseLetterReasonText = responseLetterReasonText;
        this.letterIndications = letterIndications;
        this.letterImage=letterImage;
        this.wordImage=wordImage;
        this.letterIndex=letterIndex;
    }

    public LetterPlaceResponse getLetterPlaceResponse() {
        return letterPlaceResponse;
    }

    public ToraCharacterType getTrained() {
        return trained;
    }

    public ToraCharacterType getClassified() {
        return classified;
    }

    public int getPsn() {
        return psn;
    }

    public String getResponseLetterReasonText() {
        return responseLetterReasonText;
    }

    public double getCorrectChance() {
        return correctChance;
    }

    public String getImageUUID() {
        return imageUUID;
    }

    public List<LetterIndication> getLetterIndications() {
        return letterIndications;
    }

    public byte[] getLetterImage() {
        return letterImage;
    }

    public byte[] getWordImage() {
        return wordImage;
    }

    public int getLetterIndex() {
        return letterIndex;
    }

    public void setClassified(ToraCharacterType classified) {
        this.classified = classified;
    }

    public int getLineNum() {
        return lineNum;
    }

    public void setLineNum(int lineNum) {
        this.lineNum = lineNum;
    }


    public static class LetterResponseBuilder {
        private int psn;
        private int lineNum;
        private String imageUUID;
        private ToraCharacterType trained;
        private ToraCharacterType classified;
        private double correctChance;
        LetterPlaceResponse letterPlaceResponse;
        String responseLetterReasonText;
        private List<LetterIndication> letterIndications;
        private byte[] letterImage;
        private byte[] wordImage;
        private int letterIndex;

        public LetterResponse build() {
            return new LetterResponse(psn, lineNum, imageUUID, trained,classified,correctChance, letterPlaceResponse,responseLetterReasonText, letterIndications, letterImage,wordImage, letterIndex);
        }

        public LetterResponseBuilder trained(ToraCharacterType trained) {
            this.trained = trained;
            return this;
        }

        public LetterResponseBuilder classified(ToraCharacterType classified) {
            this.classified = classified;
            return this;
        }

        public LetterResponseBuilder correctChance(double correctChance) {
            this.correctChance = correctChance;
            return this;
        }

        public LetterResponseBuilder psn(int psn) {
            this.psn = psn;
            return this;
        }

        public LetterResponseBuilder lineNum(int lineNum) {
            this.lineNum = lineNum;
            return this;
        }

        public LetterResponseBuilder letterPlaceResponse(LetterPlaceResponse letterPlaceResponse) {
            this.letterPlaceResponse = letterPlaceResponse;
            return this;
        }

        public LetterResponseBuilder responseLetterReasonText(String responseLetterReasonText) {
            this.responseLetterReasonText = responseLetterReasonText;
            return this;
        }

        public LetterResponseBuilder imageUUID(String imageUUID) {
            this.imageUUID = imageUUID;
            return this;
        }

        public LetterResponseBuilder letterIndications(List<LetterIndication> letterIndications) {
            this.letterIndications = letterIndications;
            return this;
        }

        public LetterResponseBuilder letterImage(byte[] letterImage) {
            this.letterImage = letterImage;
            return this;
        }

        public LetterResponseBuilder wordImage(byte[] wordImage) {
            this.wordImage = wordImage;
            return this;
        }

        public LetterResponseBuilder letterIndex(int letterIndex) {
            this.letterIndex = letterIndex;
            return this;
        }

    }
}
