package com.tora.backend.domain.response;

import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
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
    private String encodedLetter;
    private String encodedGridWord;
    private LetterPlaceResponse letterPlaceResponse;
    private int letterIndex;
    private String responseLetterReasonText;
    private List<LetterIndication> letterIndications;
    private transient BufferedImage letterImage;

    private LetterResponse(int psn, int lineNum, String imageUUID, ToraCharacterType trained, ToraCharacterType classified, double correctChance, String encodedLetter, String encodedGridWord, LetterPlaceResponse letterPlaceResponse, String responseLetterReasonText, List<LetterIndication> letterIndications, BufferedImage letterImage, int letterIndex) {
        this.psn = psn;
        this.lineNum = lineNum;
        this.imageUUID = imageUUID;
        this.trained = trained;
        this.classified = classified;
        this.correctChance = correctChance;
        this.encodedLetter = encodedLetter;
        this.encodedGridWord = encodedGridWord;
        this.letterPlaceResponse = letterPlaceResponse;
        this.responseLetterReasonText = responseLetterReasonText;
        this.letterIndications = letterIndications;
        this.letterImage=letterImage;
        this.letterIndex=letterIndex;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ImageIO.write(letterImage, "png", out); // png is lossless
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        letterImage=ImageIO.read(in);
    }

    public String getEncodedLetter() {
        return encodedLetter;
    }

    public String getEncodedGridWord() {
        return encodedGridWord;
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

    public BufferedImage getLetterImage() {
        return letterImage;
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
        String encodedLetter;
        String encodedGridWord;
        LetterPlaceResponse letterPlaceResponse;
        String responseLetterReasonText;
        private List<LetterIndication> letterIndications;
        private BufferedImage letterImage;
        private int letterIndex;

        public LetterResponse build() {
            return new LetterResponse(psn, lineNum, imageUUID, trained,classified,correctChance, encodedLetter,encodedGridWord,letterPlaceResponse,responseLetterReasonText, letterIndications, letterImage,letterIndex);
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

        public LetterResponseBuilder encodedLetter(String encodedLetter) {
            this.encodedLetter = encodedLetter;
            return this;
        }

        public LetterResponseBuilder encodedGridWord(String encodedGridWord) {
            this.encodedGridWord = encodedGridWord;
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

        public LetterResponseBuilder letterImage(BufferedImage letterImage) {
            this.letterImage = letterImage;
            return this;
        }

        public LetterResponseBuilder letterIndex(int letterIndex) {
            this.letterIndex = letterIndex;
            return this;
        }

    }
}
