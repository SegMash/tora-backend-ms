package com.tora.backend.domain.model.image;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * Created by SEGEVM on 11/25/2019.
 */
public class ImageHolder implements Serializable {
    int scale;
    transient BufferedImage scaleImageBuffer;
    transient BufferedImage origImage;

    public ImageHolder(BufferedImage image) {
        this.scale = image.getWidth()/1000+1;
        int newWidth=image.getWidth()/scale;
        int newHeight=image.getHeight()/scale;
        Image scaleImage=image.getScaledInstance(image.getWidth()/scale, image.getHeight()/scale, Image.SCALE_SMOOTH );
        scaleImageBuffer=new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_BINARY);
        scaleImageBuffer.getGraphics().drawImage(scaleImage,0,0,null);
    }
    public ImageHolder(BufferedImage image, BufferedImage origImage) {
        this(image);
        this.origImage = origImage;
    }

    public ImageHolder(BufferedImage image, BufferedImage origImage, int scale) {
        this.scaleImageBuffer=image;
        this.origImage=origImage;
        this.scale=scale;
    }


    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ImageIO.write(scaleImageBuffer, "png", out); // png is lossless
        ImageIO.write(origImage, "png", out); // png is lossless

    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        origImage=ImageIO.read(in);
        scaleImageBuffer=ImageIO.read(in);
        in.defaultReadObject();
    }

    public BufferedImage getImage() {
        return scaleImageBuffer;
    }

    public void setImage(BufferedImage image) {
        this.scaleImageBuffer = image;
    }

    public BufferedImage getOrigImage() {
        return origImage;
    }

    public void setOrigImage(BufferedImage origImage) {
        this.origImage = origImage;
    }

    public int getScale() {
        return scale;
    }

    public void setScale(int scale) {
        this.scale = scale;
    }
}
