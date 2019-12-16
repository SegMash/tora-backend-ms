package com.tora.backend.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.List;
import java.util.UUID;

/**
 * Created by SEGEVM on 7/19/2019.
 */
public class ComparableImageData implements Serializable{
    String uuid;
    boolean ignoreTrain;
    ToraCharacterType representCharacter;
    int xLeft;
    int yTop;
    int width;
    int height;
    int gridLeft;
    int gridRight;
    int gridTop;
    int gridBottom;
    int itemIdxInPage;
    int psn;
    int lineNum;
    List<LetterIndication> letterIndications;
    @JsonIgnore
    transient BufferedImage image;
    private byte[] imageBytes;


    public ComparableImageData() {
        this.uuid= UUID.randomUUID().toString();
        this.image = image;
        this.ignoreTrain = ignoreTrain;
        this.representCharacter = representCharacter;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ImageIO.write(image, "png", out); // png is lossless
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        image=ImageIO.read(in);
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

    public boolean isIgnoreTrain() {
        return ignoreTrain;
    }

    public void setIgnoreTrain(boolean ignoreTrain) {
        this.ignoreTrain = ignoreTrain;
    }

    public ToraCharacterType getRepresentCharacter() {
        return representCharacter;
    }

    public void setRepresentCharacter(ToraCharacterType representCharacter) {
        this.representCharacter = representCharacter;
    }

    public int getItemIdxInPage() {
        return itemIdxInPage;
    }

    public void setItemIdxInPage(int itemIdxInPage) {
        this.itemIdxInPage = itemIdxInPage;
    }

    public int getxLeft() {
        return xLeft;
    }

    public void setxLeft(int xLeft) {
        this.xLeft = xLeft;
    }

    public int getyTop() {
        return yTop;
    }

    public void setyTop(int yTop) {
        this.yTop = yTop;
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public int getGridLeft() {
        return gridLeft;
    }

    public void setGridLeft(int gridLeft) {
        this.gridLeft = gridLeft;
    }

    public int getGridRight() {
        return gridRight;
    }

    public void setGridRight(int gridRight) {
        this.gridRight = gridRight;
    }

    public int getGridTop() {
        return gridTop;
    }

    public void setGridTop(int gridTop) {
        this.gridTop = gridTop;
    }

    public int getGridBottom() {
        return gridBottom;
    }

    public void setGridBottom(int gridBottom) {
        this.gridBottom = gridBottom;
    }

    public String getUuid() {
        return uuid;
    }

    public List<LetterIndication> getLetterIndications() {
        return letterIndications;
    }

    public void setLetterIndications(List<LetterIndication> letterIndications) {
        this.letterIndications = letterIndications;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public int getLineNum() {
        return lineNum;
    }

    public void setLineNum(int lineNum) {
        this.lineNum = lineNum;
    }

    public byte[] getImageBytes() {
        return imageBytes;
    }

    public void setImageBytes(byte[] imageBytes) {
        this.imageBytes = imageBytes;
    }
}
