package com.tora.utils;

import javax.imageio.ImageIO;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.awt.image.WritableRaster;
import java.io.File;
import java.io.IOException;

/**
 * Created by SEGEVM on 7/25/2019.
 */
public class ScanUtilitiesMain {
    private static final String SCAN_FOLDER="C:\\Users\\Segevm\\Pictures\\2019-11-27\\5";
    private static final String BOOK_NAME="MAGURI";
    private static final int THRESHOLD=60;
    //600 DPI
    private static final int LEFT_RIGHT_MARGINS=110;
    private static final int THRESHOLD_FOR_MARGINS=1600;
    //200 DPI
    //private static final int LEFT_RIGHT_MARGINS=36;
    //private static final int THRESHOLD_FOR_MARGINS=530;
    private static final int START_SCAN_X=0;
    private static final int SCAN_X_FACTOR=4;
    private static final int FIX_NUMBERING=-4;
    //private static final int FIX_NUMBERING=0;
    public static void main(String[] args) throws IOException {
        new ScanUtilitiesMain().splitImages();
    }

    ScanUtilitiesMain() {
    }

    File[] scanFolder() {
        File folder=new File(SCAN_FOLDER);
        return folder.listFiles();
    }



    void splitImages() throws IOException {
        for (File file : scanFolder()) {
            String serialName=file.getName().split("\\.")[0];
            /*if (!serialName.startsWith("0")) {
                continue;
            }*/
            int doublePageNumber=Integer.parseInt(serialName);
            System.out.println(doublePageNumber);
            BufferedImage origImage=ImageIO.read(file);
            BufferedImage image=toGrayScale(origImage);
            //BufferedImage image=origImage;
            image=getBinaryImage(image,THRESHOLD);
            int[] pixels = new int[image.getHeight()*SCAN_X_FACTOR];
            int sumOfBlack=0;
            int x=START_SCAN_X;
            int leftPage2;
            int rightPage2;
            int leftPage1;
            int rightPage1;
            sumOfBlack=Integer.MAX_VALUE;
            //ignore first blacks
            while (sumOfBlack>THRESHOLD_FOR_MARGINS) {
                image.getRaster().getPixels(x, 0, SCAN_X_FACTOR, image.getHeight(), pixels);
                sumOfBlack = countBlacks(pixels);
                x++;
            }
            while (sumOfBlack<THRESHOLD_FOR_MARGINS) {
                image.getRaster().getPixels(x, 0, SCAN_X_FACTOR, image.getHeight(), pixels);
                sumOfBlack = countBlacks(pixels);
                //System.out.println("In Space:"+sumOfBlack);
                x++;
            }


            leftPage2=x-LEFT_RIGHT_MARGINS;
            long allBlacks=0;
            if (leftPage2<0) {
                leftPage2=0;
            }
            while (sumOfBlack>=THRESHOLD_FOR_MARGINS) {
                image.getRaster().getPixels(x, 0, SCAN_X_FACTOR, image.getHeight(), pixels);
                sumOfBlack = countBlacks(pixels);
                allBlacks+=sumOfBlack;
                //System.out.println("In Page:"+sumOfBlack);
                x++;
            }
            System.out.println(String.format("Average: %d",allBlacks/(x-(leftPage2+LEFT_RIGHT_MARGINS))));
            //System.exit(0);
            rightPage2=x+LEFT_RIGHT_MARGINS;
            while (sumOfBlack<THRESHOLD_FOR_MARGINS) {
                image.getRaster().getPixels(x, 0, SCAN_X_FACTOR, image.getHeight(), pixels);
                sumOfBlack = countBlacks(pixels);
                x++;
            }
            leftPage1=x-LEFT_RIGHT_MARGINS;
            if (leftPage1<leftPage2) {
                leftPage1=(leftPage2+leftPage1)/2;
                leftPage2=leftPage1;
            }
            while (sumOfBlack>=THRESHOLD_FOR_MARGINS) {
                image.getRaster().getPixels(x, 0, SCAN_X_FACTOR, image.getHeight(), pixels);
                sumOfBlack = countBlacks(pixels);
                x++;
            }
            rightPage1=x+LEFT_RIGHT_MARGINS;

            if (rightPage1>image.getWidth()) {
                rightPage1=image.getWidth();
            }
            System.out.println(String.format("Page2: %d-%d. Page1: %d-%d",leftPage2,rightPage2,leftPage1,rightPage1));
            saveSubImage(doublePageNumber*2-1,
                    origImage.getSubimage(leftPage1,0,rightPage1-leftPage1,image.getHeight()));
            saveSubImage(doublePageNumber*2,
                    origImage.getSubimage(leftPage2,0,rightPage2-leftPage2,image.getHeight()));
        }
    }


    private static void saveSubImage(int serial, BufferedImage image) throws IOException {
        String subImagesPath=String.format("%s/%s/%d.jpg",SCAN_FOLDER,BOOK_NAME,serial+FIX_NUMBERING);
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
