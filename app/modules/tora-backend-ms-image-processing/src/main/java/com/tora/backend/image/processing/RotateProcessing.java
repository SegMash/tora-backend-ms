package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.SortedSet;
import java.util.TreeSet;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 7/3/2019.
 */
@Component
public class RotateProcessing {
    private final float ROTATE_FACTOR=0.1f;
    private final int MAX_ITERATION=20;

    private final UserProfileHolder userProfileHolder;

    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    public RotateProcessing(final UserProfileHolder userProfileHolder) {
        this.userProfileHolder=userProfileHolder;
    }

    public BufferedImage splitRotateAndMergeImage(BufferedImage image,int num, int lineHeight, int numOfLines) {
        userProfileHolder.resetAngleOfImageList();
        //int num=image.getHeight()*2/image.getWidth()+1;
        int h=image.getHeight()/num;
        int prevH=0;
        java.util.List<BufferedImage> images=new ArrayList<>();
        while (true) {
            h = prevH + h;
            int newH;
            if (h+lineHeight<image.getHeight()) {
                newH = getMinBlacksForSplit(image, h,lineHeight);
            } else {
                newH=image.getHeight();
            }
            BufferedImage subImage = new BufferedImage(image.getWidth(), newH - prevH, BufferedImage.TYPE_BYTE_BINARY);
            subImage.getGraphics().setColor(Color.WHITE);
            subImage.getGraphics().fillRect(0, 0, image.getWidth(), newH - prevH);
            BufferedImage getSubImage = image.getSubimage(0, prevH, image.getWidth(), newH-prevH);
            subImage.getGraphics().drawImage(getSubImage, 0, 0, null);

            int estimateLines=numOfLines/num+1;
            float t=fineRotateImage(subImage, estimateLines);
            //System.out.println("t="+t);
            logger.info(String.format("Rotate Image with angle: %f",t));
            BufferedImage subRotatedImage=doRotate(subImage,t);
            //fixImageAfterRotate(subImage,subRotatedImage,t);
            //need to fill blacks after rotate

            //OpenCVStaticMethods.showWaitDestroy(""+prevH,OpenCVStaticMethods.img2Mat(subImage));
            //OpenCVStaticMethods.showWaitDestroy(""+prevH,OpenCVStaticMethods.img2Mat(subRotatedImage));
            images.add(subRotatedImage);
            prevH = newH;
            if (newH==image.getHeight()) {
                break;
            }
        }

        return mergeImages(images);
    }

    private BufferedImage mergeImages(java.util.List<BufferedImage> images) {
        int height=0;
        int width=0;
        for (BufferedImage img : images) {
            height+=img.getHeight();
            if (width==0) {
                width = img.getWidth();
            }
        }
        BufferedImage mergedImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_BINARY);
        mergedImage.getGraphics().setColor(Color.WHITE);
        mergedImage.getGraphics().fillRect(0, 0, width, height);
        int prevH=0;
        for (BufferedImage img : images) {
            mergedImage.getGraphics().drawImage(img,0,prevH,null);
            prevH=prevH+img.getHeight();
        }
        return mergedImage;
    }

    private int getMinBlacksForSplit(BufferedImage image, int h, int lineHeight) {
        int t=0;
        int dir=1;
        int minH=h;
        int minBlacks=Integer.MAX_VALUE;
        for (int y=h-lineHeight;y<h+lineHeight;y++) {
            int[] pixels = new int[image.getWidth()];
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            int blacks=countBlacks(pixels);
            if (blacks<minBlacks) {
                minBlacks=blacks;
                minH=y;
            }
        }
        return minH;
    }

    private float fineRotateImage(BufferedImage image, int numOfLines) {
        float bestAngle=0;
        float initAngle=-1f;
        float endAngle=1f;
        int maxMapal=getMaxMapalBetweenLines(image, numOfLines);
        for (float angle=initAngle;angle<=endAngle;angle+=ROTATE_FACTOR) {
            BufferedImage rotatedImage=doRotate(image,angle);
            int mapalAfterRotate=getMaxMapalBetweenLines(rotatedImage, numOfLines);
            if (maxMapal<mapalAfterRotate) {
                maxMapal=mapalAfterRotate;
                bestAngle=angle;
            }
        }
        return bestAngle;
    }

    private float fineRotateImage_OLD(BufferedImage image, int numOfLines) {
        float finalAngle=0;
        float angle=0;
        BufferedImage rotatedImage;
        int maxMapal=getMaxMapalBetweenLines(image, numOfLines);
        angle=ROTATE_FACTOR;
        finalAngle=0;
        rotatedImage=doRotate(image,angle);
        //Step 1. Find the first good direction
        int direction=-1;
        int mapalAfterRotate=getMaxMapalBetweenLines(rotatedImage, numOfLines);
        if (mapalAfterRotate>maxMapal) {
            maxMapal=mapalAfterRotate;
            direction=1;
        }
        rotatedImage=image;
        int iter=0;
        while (iter++<MAX_ITERATION) {
            angle=(ROTATE_FACTOR*direction);
            rotatedImage=doRotate(rotatedImage,angle);
            mapalAfterRotate=getMaxMapalBetweenLines(rotatedImage, numOfLines);
            if (mapalAfterRotate<maxMapal) {
                break;
            } else {
                maxMapal=mapalAfterRotate;
                finalAngle=finalAngle+angle;
            }
        }
        direction*=-1;
        iter=0;
        while (iter++<MAX_ITERATION) {
            angle=(ROTATE_FACTOR*direction);
            BufferedImage afterRotatedImage=doRotate(rotatedImage,angle);
            mapalAfterRotate=getMaxMapalBetweenLines(afterRotatedImage, numOfLines);
            if (mapalAfterRotate<maxMapal) {
                break;
            } else {
                maxMapal=mapalAfterRotate;
                finalAngle=finalAngle+angle;
                rotatedImage=afterRotatedImage;
            }
        }
        //System.out.println("Finally Mam Mapal After rotate:"+maxMapal);

        //System.out.println("Total rotate angle:"+finalAngle);
        return finalAngle;
    }


    private BufferedImage doRotate(BufferedImage image,float angle) {
        //System.out.println("rotate angle:"+angle);
        userProfileHolder.addAngleOfImageList(angle);
        //logger.info("Adding Angle:"+angle);

        AffineTransform trans=new AffineTransform();
        int addH=(int)(Math.tan(Math.toRadians(angle))*image.getWidth());
        BufferedImage rotated=new BufferedImage(image.getWidth(), image.getHeight()+addH, BufferedImage.TYPE_BYTE_BINARY);
        Graphics2D g2d=rotated.createGraphics();
        trans.rotate(Math.toRadians(angle));
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0,0,image.getWidth(),image.getHeight()+addH);
        g2d.setTransform(trans);
        if (angle>=0) {
            g2d.drawImage(image, 0, 0, null);
        } else {
            g2d.drawImage(image, 0, addH, null);
        }
        return rotated;
    }

    private static BufferedImage doRotateGray(BufferedImage image,float angle) {
        //System.out.println("rotate angle:"+angle);
        AffineTransform trans=new AffineTransform();
        BufferedImage rotated=new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
        Graphics2D g2d=rotated.createGraphics();
        trans.rotate(Math.toRadians(angle));
        g2d.fillRect(0,0,image.getWidth(),image.getHeight());
        g2d.setTransform(trans);
        g2d.drawImage(image, 0, 0, null);
        return rotated;
    }

    private int getMaxMapalBetweenLines(BufferedImage image, int numOfLines) {
        SortedSet<Integer> sortedSet=new TreeSet<>();
        int sumOfBlacks[]=new int[image.getHeight()];
        for (int y=0;y<image.getHeight();y++) {
            int[] pixels = new int[image.getWidth()];
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            sumOfBlacks[y]=countBlacks(pixels);
            if (y>0) {
                int mapal=sumOfBlacks[y]-sumOfBlacks[y-1];
                if (sortedSet.size()<numOfLines) {
                    sortedSet.add(mapal);
                } else {
                    sortedSet.remove(sortedSet.first());
                    sortedSet.add(mapal);
                }
            }
        }
        Iterator value = sortedSet.iterator();
        int totalMapals=0;
        for (Integer mapal : sortedSet) {
            totalMapals+=mapal;
        }
        //System.out.println(totalMapals);
        return totalMapals;
    }

    private void fixImageAfterRotate(BufferedImage origImage, BufferedImage image, float angle) {
        int black = Color.BLACK.getRGB();
        int[] pixels = new int[origImage.getWidth()];
        int addH = (int) (Math.tan(Math.toRadians(angle)) * image.getWidth());
        if (angle>0) {
            origImage.getRaster().getPixels(0, 0, origImage.getWidth(), 1, pixels);
            for (int x = 0; x < origImage.getWidth(); x++) {
                if (pixels[x] == 0) {//black
                    int h = (int) (Math.tan(Math.toRadians(angle)) * x);
                    for (int y = 0; y <= h; y++) {
                        image.setRGB(x, y, Color.WHITE.getRGB());
                    }
                }
            }
            /*origImage.getRaster().getPixels(0, origImage.getHeight()-1, origImage.getWidth(), 1, pixels);
            for (int x = 0; x < origImage.getWidth(); x++) {
                if (pixels[x] == 0) {//black
                    int h = (int) (Math.tan(Math.toRadians(angle)) * x);
                    for (int y = image.getHeight()-h; y < image.getHeight(); y++) {
                        image.setRGB(x, y, black);
                    }
                }
            }*/
        }
    }
}
