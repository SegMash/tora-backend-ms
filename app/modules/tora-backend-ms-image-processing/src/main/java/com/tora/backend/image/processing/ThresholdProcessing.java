package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.FineTuningRequest;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.enums.FineTuningAlgorithm;
import com.tora.backend.domain.model.image.ImageMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.*;

/**
 * Created by SEGEVM on 7/3/2019.
 */
@Component
public class ThresholdProcessing {

    final static int THRESHOLD_FOR_TEST=170;
    final static int PLAY_THRESHOLD=60;
    Logger logger = LoggerFactory.getLogger(this.getClass());

    final RotateProcessing rotateProcessing;
    final ImageProcessing imageProcessing;
    private final UserProfileHolder userProfileHolder;

    @Autowired
    public ThresholdProcessing(final RotateProcessing rotateProcessing,
                               final ImageProcessing imageProcessing,
                               final UserProfileHolder userProfileHolder) {
        this.rotateProcessing=rotateProcessing;
        this.imageProcessing=imageProcessing;
        this.userProfileHolder=userProfileHolder;

    }

    public BufferedImage getGrayScale(BufferedImage colorImage) {
        colorImage=stretchHistogram(colorImage);
        BufferedImage grayImage=toGrayScale(colorImage);
        return grayImage;
    }

    public int getFineThresholdImage(BufferedImage image, ImageMetadata imageMetadata, FineTuningRequest fineTuningRequest) {
        //grayImage=doSharp(grayImage);
        int minGap=Integer.MAX_VALUE;
        //int bestThreshold=THRESHOLD_FOR_TEST;
        //int initThreshold = getInitThreshold(grayImage);
        //System.out.println("Init Threshold:"+initThreshold);

        int lowerThresholdLimit=fineTuningRequest.getMinThreshold();
        int upperThresholdLimit=fineTuningRequest.getMaxThreshold();
        int bestThreshold=imageMetadata.getThreshold();
        if (FineTuningAlgorithm.MEDIAN.equals(fineTuningRequest.getAlgorithm())) {
            RecouriveHelperClass helper=new RecouriveHelperClass(Integer.MAX_VALUE,0);
            bestThreshold=searchThresholdRecourive(image,imageMetadata,lowerThresholdLimit,upperThresholdLimit, helper);
        }

        //int bestThreshold=170;
        //int bestThreshold=searchThresholdNaive(image,currentPage,initThreshold-30,initThreshold+30);
        //int bestThreshold=searchBetterThreshold(image,currentPage,initThreshold);
        //int bestThreshold=searchThresholdNaive(image,currentPage,106,106);
        /*if (helper.getMinGap()<helper.getRecourGap()) {
            bestThreshold=helper.getMinGapThreshold();
        }*/

        /*System.out.println("******  Doing More find tuning ********");
        //The next command should fix the bad words and merge them into "rotatedImage" object.
        //We must find minSpaceOfWord that will give us exactly the mount of words!
        BufferedImage rotatedImage=null;
        int sumOfWords=0;
        int direction=1;
        int step=0;
        boolean swapDirection=true;
        while (sumOfWords!=currentPage.getNumOfWords() && bestThreshold>1 && bestThreshold<254) {
            bestThreshold=bestThreshold+step*direction;
            if (bestThreshold<1 || bestThreshold>254) {
                if (!swapDirection) {
                    break; //Threshold not found - bad picture!!!
                }
                direction*=-1;
                bestThreshold=bestThreshold+step*direction;
                swapDirection=false;
            }
            if (swapDirection) {
                direction *= -1;
            }
            step++;
            BufferedImage binaryImage=geBinarytImage(grayImage,bestThreshold);
            userProfileHolder.getUserProfile().getAngleOfImageList().clear();
            float angle=rotateProcessing.fineRotateImage(binaryImage);
            rotatedImage=rotateProcessing.doRotate(binaryImage,angle);
            sumOfWords=imageProcessing.findEstimateNumOfWords(rotatedImage, currentPage.getNumOfWords());
            System.out.println("sumOfWords:"+sumOfWords+" Threshold:"+bestThreshold);
        }*/

/*
        int bestThreshold=166;
*/


        /*userProfileHolder.setImageThreshold(bestThreshold);
        BufferedImage saveGrayImage=grayImage;
        for (Float angle : userProfileHolder.getUserProfile().getAngleOfImageList()) {
            saveGrayImage=RotateProcessing.doRotateGray(saveGrayImage,angle);
        }

        userProfileHolder.setGrayImage(saveGrayImage);
        */
        System.out.println("******  Best Threshold for this page:"+bestThreshold);

        /*java.util.List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(rotatedImage,currentPage,true, false);
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            //if (comparableImageData.getWidth()>90 || comparableImageData.getWidth()<10) {
                System.out.println(comparableImageData.getRepresentCharacter() + " " + comparableImageData.getWidth());
            //}
        }*/
        //java.util.List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(rotatedImage,currentPage,false, true);

        return bestThreshold;
        /*for (int currentThresholds=initThreshold-PLAY_THRESHOLD;currentThresholds<initThreshold+PLAY_THRESHOLD;currentThresholds++) {
            BufferedImage binaryImage=geBinarytImage(image,currentThresholds);
            BufferedImage rotatedImage=rotateProcessing.fineRotateImage(binaryImage);
            int estimateNumOfWords=imageProcessing.findEstimateNumOfWords(rotatedImage, currentPage.getNumOfWords());
            if (estimateNumOfWords==0) {
                continue;
            }
            java.util.List<BufferedImage> comparableImagesList=imageProcessing.getComparableLetters(rotatedImage,currentPage,false);
            if (comparableImagesList==null) {
                continue;
            }
            System.out.println("Threshold:" + currentThresholds+",  Estimate Words:"+estimateNumOfWords+", Expected Letters:"+currentPage.getNumOfWords()
            +" Estimate Letters:"+comparableImagesList.size()+" Expected Letters:"+currentPage.getNumOfLetters());
            if (minGap>=(Math.abs(estimateNumOfWords-currentPage.getNumOfWords()))) {
                minGap=Math.abs(estimateNumOfWords-currentPage.getNumOfWords());
                bestThreshold=currentThresholds;
                bestImage=rotatedImage;
                toraProfile.setThreshold(bestThreshold);
                if (minGap==0) {
                    break;
                }
            }
        return bestImage;
        }*/
    }


    public BufferedImage getThresholdImage(BufferedImage image,int threshold) {
        //Mat imgMat=OpenCVStaticMethods.convertBufferedImageToMat(image);
        //imgMat=OpenCVStaticMethods.toBlackWhite(imgMat,threshold);
        //BufferedImage binaryImage=OpenCVStaticMethods.mat2Img(imgMat);
        BufferedImage binaryImage=geBinarytImage(image,threshold);

        /*float angle=rotateProcessing.fineRotateImage(binaryImage,28);
        BufferedImage rotatedImage=rotateProcessing.doRotate(binaryImage,angle);*/
        //BufferedImage rotatedImage=binaryImage;
        //imageProcessing.findEstimateNumOfWords(rotatedImage, page.getNumOfWords());
        return binaryImage;
    }
    private int searchBetterThreshold(BufferedImage image, ImageMetadata imageMetadata, int startThreshold) {
        int bestThreshold=startThreshold;
        int currThreshold=startThreshold;
        int direction=1;
        int prevValue=Integer.MAX_VALUE;
        int targetValue=imageMetadata.getPageData().getNumOfLetters();

        int currentValue=Math.abs(targetValue-getNumOfBadLetters(image,imageMetadata,currThreshold));
        System.out.println("Threshold:" + currThreshold+", Gap:"+currentValue+" Expected Letters:"+imageMetadata.getPageData().getNumOfLetters());
        int bestValue=Integer.MAX_VALUE;

        while (currentValue<prevValue) {
            prevValue=currentValue;
            bestThreshold=currThreshold;
            bestValue=currentValue;
            currThreshold+=direction;
            currentValue=Math.abs(targetValue-getNumOfBadLetters(image,imageMetadata,currThreshold));
            System.out.println("Threshold:" + currThreshold+", Gap:"+currentValue+" Expected Letters:"+imageMetadata.getPageData().getNumOfLetters());
        }
        currThreshold=startThreshold;
        direction=-1;
        currentValue=Math.abs(targetValue-getNumOfBadLetters(image,imageMetadata,currThreshold));
        System.out.println("Threshold:" + currThreshold+", Gap:"+currentValue+" Expected Letters:"+imageMetadata.getPageData().getNumOfLetters());
        prevValue=Integer.MAX_VALUE;
        while (currentValue<prevValue) {
            prevValue=currentValue;
            if (bestValue>currentValue) {
                bestThreshold = currThreshold;
                bestValue = currentValue;
            }
            currThreshold+=direction;
            currentValue=Math.abs(targetValue-getNumOfBadLetters(image,imageMetadata,currThreshold));
            System.out.println("Threshold:" + currThreshold+", Gap:"+currentValue+" Expected Letters:"+imageMetadata.getPageData().getNumOfLetters());
        }

        return bestThreshold;
    }
    private int searchThresholdNaive(BufferedImage image, ImageMetadata imageMetadata, int startThreshold, int endThreshold) {
        int currThreshold=startThreshold;
        int minValue=Integer.MAX_VALUE;
        int minThreshold=startThreshold;
        while (currThreshold<=endThreshold) {
            int currentValue=getNumOfBadLetters(image,imageMetadata,currThreshold);
            System.out.println("Threshold:" + currThreshold+", Bad Letters: "+currentValue+" Letters In document:"+imageMetadata.getPageData().getNumOfLetters());
            if (currentValue<minValue) {
                minValue=currentValue;
                minThreshold=currThreshold;
                if (minValue==0) {
                    return currentValue;
                }
            }
            currThreshold++;
        }
        return minThreshold;
    }

    private int searchThresholdRecourive(BufferedImage image, ImageMetadata imageMetadata, int startThreshold, int endThreshold, RecouriveHelperClass helper) {
        if (startThreshold==endThreshold || startThreshold==endThreshold-1) {
            return startThreshold;
        }
        /* these lines were commented out to save time.
        if (startThreshold==endThreshold-1) {
            return endThreshold;
            int valueOfStart=Math.abs(getNumOfLetters(image,page,startThreshold)-page.getNumOfLetters());
            int valueOfEnd=Math.abs(getNumOfLetters(image,page,endThreshold)-page.getNumOfLetters());
            return (valueOfEnd<valueOfStart?endThreshold:startThreshold);
        }*/
        int avgThreshold=(startThreshold+endThreshold)/2;
        int currentValue;
        try {
            currentValue = getNumOfAllLetters(image, imageMetadata, avgThreshold);
        } catch (RuntimeException e) {
            currentValue=0;
        }
        int gap=Math.abs(currentValue-imageMetadata.getPageData().getNumOfLetters());
        helper.setRecourGap(gap);
        if (helper.getMinGap()>gap) {
            helper.setMinGap(gap);
            helper.setMinGapThreshold(avgThreshold);
        }
        logger.info(String.format("Threshold: %d, Fetch Letters: %d. Expected Letters: %d",avgThreshold,currentValue,imageMetadata.getPageData().getNumOfLetters()));
        //System.out.println("Threshold:" + avgThreshold+", Fetch Letters:"+currentValue+" Expected Letters:"+imageMetadata.getPageData().getNumOfLetters());
        if (currentValue==imageMetadata.getPageData().getNumOfLetters()) {
            return avgThreshold;
        } else {
            if (currentValue > imageMetadata.getPageData().getNumOfLetters()) { //more letters - needs to increase threshold
                return searchThresholdRecourive(image,imageMetadata,avgThreshold,endThreshold, helper);
            } else { //less letters - needs to decrease threshold
                return searchThresholdRecourive(image,imageMetadata,startThreshold, avgThreshold, helper);
            }
        }
    }

    private int getNumOfAllLetters(BufferedImage image, ImageMetadata imageMetadata, int threshold ) {
        java.util.List<ComparableImageData> comparableImageDataList=getComarableImageList(image,imageMetadata,threshold);
        if (comparableImageDataList==null) {
            return 0;
        } else {
            return comparableImageDataList.size();
        }
    }


    private int getNumOfBadLetters(BufferedImage image, ImageMetadata imageMetadata, int threshold) {
        java.util.List<ComparableImageData> comparableImageDataList=getComarableImageList(image,imageMetadata,threshold);
        if (comparableImageDataList==null) {
            return 0;
        }
        System.out.println("Threshold:"+threshold+" Total Num Of Letters:"+comparableImageDataList.size());
        int sumOfBadLetters=0;
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            if (comparableImageData.isIgnoreTrain()) {
                sumOfBadLetters++;
            }
        }
        //return comparableImageDataList.size();
        return sumOfBadLetters;
    }

    private java.util.List<ComparableImageData>  getComarableImageList(BufferedImage image, ImageMetadata imageMetadata, int threshold) {
        BufferedImage binaryImage=geBinarytImage(image,threshold);
        //Mat bwImage= OpenCVStaticMethods.toBlackWhite(OpenCVStaticMethods.convertBufferedImageToMat(image),threshold);
        //BufferedImage binaryImage=OpenCVStaticMethods.mat2Img(bwImage);
        /*float angle=rotateProcessing.fineRotateImage(binaryImage,28);

        BufferedImage rotatedImage=rotateProcessing.doRotate(binaryImage,angle);*/

        binaryImage=rotateProcessing.splitRotateAndMergeImage(binaryImage,1, 60,imageMetadata.getPageData().getNumOfLines());
        java.util.List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(binaryImage,imageMetadata,false, false);
        return comparableImageDataList;
    }

    public static BufferedImage toGrayScale(BufferedImage image) {
        if (image.getColorModel().getColorSpace().getType()==ColorSpace.TYPE_GRAY) {
            return image;
        }
        ColorSpace cs = ColorSpace.getInstance(ColorSpace.CS_GRAY);
        ColorConvertOp op = new ColorConvertOp(cs, null);
        BufferedImage bufferedImage = new BufferedImage(image.getWidth(), image.getHeight(),
                BufferedImage.TYPE_BYTE_INDEXED);
        bufferedImage = op.filter(image, null);
        return bufferedImage;
    }

    private int getInitThreshold(BufferedImage image) {
        int[] histogram = buildhHistogram(image,3);
        int highestMapal=0;
        int point1=0,point2=0;
        boolean inDown=false;
        for (int i=0;i<histogram.length-1;i++) {
            //System.out.println(histogram[i]);
            int currentMapal=histogram[i]-histogram[i+1];
            if (highestMapal<currentMapal) {
                highestMapal=currentMapal;
                point1=i;
            }
        }
        for (int i=point1+1;i<histogram.length-1;i++) {
            int currentMapal=histogram[i]-histogram[i+1];
            if (currentMapal<0) {
                point2=i;
                break;
            } else {
                point2=i;
            }
        }
        int avg=(point1+point2)/2;
        avg*=3;
        return avg;
    }


    private BufferedImage stretchHistogram(BufferedImage image) {
        int[] hist=buildhHistogram(image,1);
        int width=image.getWidth();
        int height=image.getHeight();
        int minIndex=-1;
        int max=Integer.MIN_VALUE;
        int maxIndex=0;
        for (int i=0;i<256;i++) {
            if (minIndex==-1 && hist[i]!=0) {
                minIndex=i;
            }
            if (max<hist[255-i] && 255-i>minIndex)  {
                max=hist[255-i];
                maxIndex=255-i;
            }
        }
        int[] r = new int[width * height];
        int[] g = new int[width * height];
        int[] b = new int[width * height];
        int[] e = new int[width * height];
        int[] data = new int[width * height];
        image.getRGB(0, 0, width, height, data, 0, width);
        int[] old_histogram_r = new int[256];
        int[] old_histogram_g = new int[256];
        int[] old_histogram_b = new int[256];

        int[] new_histogram_r = new int[256];
        int[] new_histogram_g = new int[256];
        int[] new_histogram_b = new int[256];

        for (int i = 0; i < (height * width); i++) {
            r[i] = (int) ((data[i] >> 16) & 0xff);  //shift 3rd byte to first byte location
            g[i] = (int) ((data[i] >> 8) & 0xff);   //shift 2nd byte to first byte location
            b[i] = (int) (data[i] & 0xff);          //it is already at first byte location

            old_histogram_r[r[i]]++;
            old_histogram_g[g[i]]++;
            old_histogram_b[b[i]]++;

            //stretch them to 0 to 255
            r[i] = (int) (1.0*( r[i] - minIndex) / (maxIndex - minIndex) * 255);
            g[i] = (int) (1.0*( g[i] - minIndex) / (maxIndex - minIndex) * 255);
            b[i] = (int) (1.0*( b[i] - minIndex) / (maxIndex - minIndex) * 255);

            if(r[i]> 255) r[i]=255;
            if(g[i]> 255) g[i]=255;
            if(b[i]> 255) b[i]=255;

            if(r[i]<0) r[i]=0;
            if(g[i]<0) g[i]=0;
            if(b[i]<0) b[i]=0;

            new_histogram_r[r[i]]++;
            new_histogram_g[g[i]]++;
            new_histogram_b[b[i]]++;
            //convert it back
            e[i] = (r[i] << 16) | (g[i] << 8) | b[i];
        }
        image.setRGB(0, 0, width, height, e, 0, width);
        return image;
    }

    public static int[] buildhHistogram(BufferedImage image, int factor) {
        int[] histogram = new int[256/factor+1];
        for (int y=0;y<image.getHeight();y++) {
            for (int x=0;x<image.getWidth();x++) {
                histogram[new Color(image.getRGB(x,y)).getRed()/factor]++;
            }
        }
        return histogram;
    }
    public static BufferedImage geBinarytImage(BufferedImage image, int threshold) {
        BufferedImage result = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_BYTE_BINARY);
        WritableRaster rasterSource= image.getRaster();

        WritableRaster rasterTarget = result.getRaster();
        int[] pixels = new int[image.getWidth()];
        for (int y = 0; y < image.getHeight(); y++) {
            try {
                rasterSource.getPixels(0, y, image.getWidth(), 1, pixels);
            } catch (RuntimeException e) {
                throw e;
            }
            for (int i = 0; i < pixels.length; i++) {
                if (pixels[i] < threshold) pixels[i] = 0;
                //else pixels[i] = 255;
                else pixels[i] = 1;
            }
            rasterTarget.setPixels(0, y, image.getWidth(), 1, pixels);
        }
        cleanDust(result);
        return result;
    }

    public static void cleanDust(BufferedImage image) {
        int black=Color.BLACK.getRGB();
        int write=Color.WHITE.getRGB();

        BufferedImage paddingImage = new BufferedImage(
                image.getWidth()+2,
                image.getHeight()+2,
                BufferedImage.TYPE_BYTE_BINARY);
        paddingImage.getGraphics().setColor(Color.WHITE);
        paddingImage.getGraphics().fillRect(0,0,image.getWidth()+2, image.getHeight()+2);
        paddingImage.getGraphics().drawImage(image,1,1,null);
        for (int px=1;px<paddingImage.getWidth()-1;px++) {
            for (int py=1;py<paddingImage.getHeight()-1;py++) {
                if (paddingImage.getRGB(px,py)==black &&
                        paddingImage.getRGB(px-1,py-1)==write &&
                        paddingImage.getRGB(px,py-1)==write &&
                        paddingImage.getRGB(px+1,py-1)==write &&
                        paddingImage.getRGB(px-1,py)==write &&
                        paddingImage.getRGB(px+1,py)==write &&
                        paddingImage.getRGB(px-1,py+1)==write &&
                        paddingImage.getRGB(px,py+1)==write &&
                        paddingImage.getRGB(px+1,py+1)==write) {
                    image.setRGB(px-1,py-1,write);
                }
            }
        }
    }


    public static BufferedImage doSharp(BufferedImage image) {
        /*GraphicsEnvironment graphicsEnvironment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice graphicsDevice = graphicsEnvironment.getDefaultScreenDevice();
        GraphicsConfiguration graphicsConfiguration = graphicsDevice.getDefaultConfiguration();
        BufferedImage targetImage = graphicsConfiguration.createCompatibleImage(image.getWidth(null), image.getHeight(null), Transparency.BITMASK);*/
        Kernel kernel = new Kernel(3, 3,
                new float[]{
                        -1, -1, -1,
                        -1, 9, -1,
                        -1, -1, -1});
        BufferedImageOp op = new ConvolveOp(kernel);
        image = op.filter(image, null);
        return image;
    }

    public static void drawHistogram(Graphics g, int[] hist) {
        for (int i=0;i<hist.length-1;i++) {
            int h=hist[i]/50;
            int x=i*3;
            //g.dra  wRect(x,1100-h,2,h);
        }

    }

    class RecouriveHelperClass {
        int minGap;
        int minGapThreshold;
        int recourGap;

        public RecouriveHelperClass(int minGap, int minGapThreshold) {
            this.minGap = minGap;
            this.minGapThreshold = minGapThreshold;
        }

        public int getMinGap() {
            return minGap;
        }

        public void setMinGap(int minGap) {
            this.minGap = minGap;
        }

        public int getMinGapThreshold() {
            return minGapThreshold;
        }

        public void setMinGapThreshold(int minGapThreshold) {
            this.minGapThreshold = minGapThreshold;
        }

        public int getRecourGap() {
            return recourGap;
        }

        public void setRecourGap(int recourGap) {
            this.recourGap = recourGap;
        }
    }
}
