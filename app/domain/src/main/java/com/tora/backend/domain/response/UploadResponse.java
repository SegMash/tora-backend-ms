package com.tora.backend.domain.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.model.ComparableImageData;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 7/31/2019.
 */
public class UploadResponse implements Serializable {
    int numOfExpectedLetters;
    List<ComparableImageData> listOfLetters;
    int threshold;
    int psn;
    @JsonIgnore
    BufferedImage image;
    byte[] imageBytes;



    public UploadResponse(int psn, List<ComparableImageData> listOfLetters, int numOfExpectedLetters, int threshold) {
        this.psn = psn;
        this.numOfExpectedLetters = numOfExpectedLetters;
        this.listOfLetters = listOfLetters;
        this.threshold = threshold;
    }

    public int getNumOfExpectedLetters() {
        return numOfExpectedLetters;
    }

    public void setNumOfExpectedLetters(int numOfExpectedLetters) {
        this.numOfExpectedLetters = numOfExpectedLetters;
    }

    public List<ComparableImageData> getListOfLetters() {
        return listOfLetters;
    }

    public void setListOfLetters(List<ComparableImageData> listOfLetters) {
        this.listOfLetters = listOfLetters;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public BufferedImage getImage() {
        return CommonMethods.getBufferedImage(imageBytes);
    }

    public void setImage(BufferedImage image) {
        this.image = image;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", bos);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        imageBytes = bos.toByteArray();
    }

    public String getRestResponse() {
        StringBuilder sb=new StringBuilder();
        sb.append("{");
        sb.append("\"psn\" : ").append(psn).append(",");
        sb.append("\"numOfExpectedLetters\" : ").append(numOfExpectedLetters).append(",");
        sb.append("\"numOfLetters\" : ").append(listOfLetters.size());
        sb.append("\"threshold\" : ").append(threshold);
        sb.append("}");
        return sb.toString();
    }
}
