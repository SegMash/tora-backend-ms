package com.tora.utils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;

/**
 * Created by SEGEVM on 7/25/2019.
 */
public class ScaleUtilityMain {
    private static final String INPUT_FOLDER="C:\\Users\\Segevm\\Pictures\\2020-03-05\\ESTER2";
    private static final String OUT_FOLDER="C:\\Users\\Segevm\\Pictures\\2020-03-05\\ESTER3";
    private static final float SCALE_FACTOR=0.5f;
    public static void main(String[] args) throws IOException {
        new ScaleUtilityMain().scaleImages();
    }

    ScaleUtilityMain() {
    }

    File[] scanFolder() {
        File folder=new File(INPUT_FOLDER);
        return folder.listFiles();
    }



    void scaleImages() throws IOException {
        for (File file : scanFolder()) {
            if (file.getName().endsWith(".jpg")) {
                System.out.println("Process file: "+file.getName());
                BufferedImage inputImage = ImageIO.read(file);

                int scaledWidth=(int)(SCALE_FACTOR*inputImage.getWidth());
                int scaledHeight=(int)(SCALE_FACTOR*inputImage.getHeight());
                BufferedImage outputImage = new BufferedImage(scaledWidth, scaledHeight, inputImage.getType());
                // scales the input image to the output image
                Graphics2D g2d = outputImage.createGraphics();
                g2d.drawImage(inputImage, 0, 0, scaledWidth, scaledHeight, null);
                g2d.dispose();
                saveScalesImage(file.getName(),outputImage);
                /*BufferedImage grayImage=toGrayScale(inputImage);
                saveScalesImage(file.getName(),grayImage);*/
            }
        }
    }


    private static void saveScalesImage(String fileName, BufferedImage image) throws IOException {
        String subImagesPath=String.format("%s/%s",OUT_FOLDER,fileName);
        checkDir(subImagesPath);
        ImageIO.write(image, "jpg", new File(subImagesPath));
    }

    private static void checkDir(String filePath) {
        File directory=new File(filePath).getParentFile();
        if (!directory.exists()) {
            if (!directory.getParentFile().exists()) {
                directory.getParentFile().mkdir();
            }
            directory.mkdir();
        }
    }


    private static int countBlacks(int[] pixels) {
        int sumOfBlacks=0;
        for (int p : pixels) {
            if (p==0) {
                sumOfBlacks++;
            }
        }
        return sumOfBlacks;
    }

    public static BufferedImage toGrayScale(BufferedImage image) {
        if (image.getColorModel().getColorSpace().getType()== ColorSpace.TYPE_GRAY) {
            return image;
        }
        ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);
        ColorConvertOp op = new ColorConvertOp(cs, null);
        BufferedImage bufferedImage = new BufferedImage(200, 200,
                BufferedImage.TYPE_BYTE_INDEXED);
        bufferedImage = op.filter(image, null);
        return bufferedImage;
    }

    public static BufferedImage getBinaryImage(BufferedImage image, int threshold) {
        BufferedImage result = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY);
        //result.getGraphics().drawImage(image, 0, 0, null);
        WritableRaster rasterSource= image.getRaster();
        WritableRaster rasterTarget = result.getRaster();
        int[] pixels = new int[image.getWidth()];
        for (int y = 0; y < image.getHeight(); y++) {
            rasterSource.getPixels(0, y, image.getWidth(), 1, pixels);
            for (int i = 0; i < pixels.length; i++) {
                if (pixels[i] < threshold) pixels[i] = 0;
                    //else pixels[i] = 255;
                else pixels[i] = 1;
            }
            rasterTarget.setPixels(0, y, image.getWidth(), 1, pixels);
        }
        return result;
    }

}
