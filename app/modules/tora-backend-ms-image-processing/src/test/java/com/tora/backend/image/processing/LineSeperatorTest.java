package com.tora.backend.image.processing;

import com.tora.backend.content.helpers.PageCalculations;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.content.managers.core.ToraDataManagerImpl;
import com.tora.backend.content.readers.HumashMamreFileReader;
import com.tora.backend.content.readers.PagesDataReader;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.image.opencv.OpenCVStaticMethods;
import org.junit.Before;
import org.junit.Test;
import org.opencv.core.Core;
import org.opencv.core.Mat;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Paths;

/**
 * Created by SEGEVM on 9/28/2019.
 */

public class LineSeperatorTest {
    //private final static String IMAGE="8.jpg";
    private final static int THRESHOLD = 50;
    private final static float RESIZE_FACTOR=0.1f;
    private final static String BASE_PATH_IMAGES_PATTERN="Megila_108/%d.jpg";
    private final static int NUM_OF_LINES=28;
    private final static NosachType nosach=NosachType.MEGILA_TEMAN;

    private LineSeperator lineSeperator;
    private RotateProcessing rotateProcessing;
    private SpaceWidthGetter spaceWidthGetter;
    private ThresholdProcessing thresholdProcessing;
    private ImageProcessing imageProcessing;
    private TagsRemover tagsRemover;
    private BoldThinVerticals boldThinVerticals;
    private ExtractLetters extractLetters;
    private ToraDataManager toraDataManager;
    private BufferedImage image;
    private Mat canny;
    private int PAGES_TO_TEST[]=new int[]{1};

    @Before
    public void setUp() throws Exception {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        UserProfileHolder userProfileHolder=new UserProfileHolder();
        userProfileHolder.setNumOfLines(NUM_OF_LINES);
        //userProfileHolder.setAverageOfLetterWidth(59);
        rotateProcessing = new RotateProcessing(userProfileHolder);
        lineSeperator = new LineSeperator(userProfileHolder,rotateProcessing);
        spaceWidthGetter = new SpaceWidthGetter(userProfileHolder);
        extractLetters = new ExtractLetters(userProfileHolder,lineSeperator,spaceWidthGetter);
        tagsRemover = new TagsRemover();
        boldThinVerticals = new BoldThinVerticals(userProfileHolder);
        toraDataManager = new ToraDataManagerImpl(
                new HumashMamreFileReader(),
                new PagesDataReader(),
                new PageCalculations(),
                userProfileHolder);
        imageProcessing = new ImageProcessing(userProfileHolder,extractLetters,tagsRemover,boldThinVerticals,toraDataManager);
        thresholdProcessing=new ThresholdProcessing(rotateProcessing,imageProcessing,userProfileHolder);
        ((ToraDataManagerImpl)toraDataManager).init();
    }

    @Test
    public void testLines() throws Exception {
        for (int i : PAGES_TO_TEST) {
        //for (int i=1;i<=16;i++) {
            /*if (i==13) {
                continue;
            }*/
            String imageFileName=String.format(BASE_PATH_IMAGES_PATTERN,i);
            URL res = getClass().getClassLoader().getResource(imageFileName);
            File file = Paths.get(res.toURI()).toFile();
            image = ImageIO.read(file);
            //OpenCVStaticMethods.showWaitDestroy(imageFileName,OpenCVStaticMethods.img2Mat(image));
            BufferedImage grayImage=thresholdProcessing.getGrayScale(image);
            image=thresholdProcessing.getThresholdImage(grayImage,THRESHOLD);
            //OpenCVStaticMethods.showWaitDestroy(imageFileName,OpenCVStaticMethods.img2Mat(image));

            canny=new Mat();
            Imgproc.Canny(OpenCVStaticMethods.img2Mat(image), canny, 0, 1, 3, false);
            Core.bitwise_not(canny,canny);
            image=OpenCVStaticMethods.mat2Img(canny);


            //float t=rotateProcessing.fineRotateImage(image);
            //image=rotateProcessing.doRotate(image,t);
            //canny=OpenCVStaticMethods.img2Mat(image);
            Page page=toraDataManager.getToraPagesData(nosach).get(i);
            image=rotateProcessing.splitRotateAndMergeImage(image,1, 60, NUM_OF_LINES);
            int numOfLines=(page!=null)?page.getPageData().getNumOfLines():toraDataManager.getToraData(nosach).getNumOfLines();
            int[] lines=lineSeperator.findLinesBorders(image, numOfLines);
            drawLines(lines);
            Mat ocvImage=OpenCVStaticMethods.resizeMat(
                    OpenCVStaticMethods.img2Mat(image),
                    RESIZE_FACTOR);
            //ocvImage=ocvImage.submat(0,200,0,ocvImage.cols());
            OpenCVStaticMethods.showWaitDestroy(imageFileName,ocvImage);
        }
    }

    private void drawLines(int[] lines) {
        Graphics g=image.getGraphics();
        g.setColor(Color.BLACK);

        //Check
        int sum=0;
        for (int i=0;i<lines.length;i+=2) {
            int lineHeight=lines[i+1]-lines[i];
            sum+=lineHeight;
            System.out.println(String.format("%d: %d",(i/2),lines[i+1]-lines[i]));
        }
        int avgLine=sum/(lines.length/2);
        System.out.println(String.format("Average: %d",avgLine));

        for (int line : lines) {
            /*g.drawLine(0, line-4, image.getWidth(), line-4);
            g.drawLine(0, line-3, image.getWidth(), line-3);
            */g.drawLine(0, line-2, image.getWidth(), line-2);
            g.drawLine(0, line-1, image.getWidth(), line-1);
            g.drawLine(0, line, image.getWidth(), line);
            System.out.println("y="+line);
            g.drawLine(0, line+1, image.getWidth(), line+1);
            g.drawLine(0, line+2, image.getWidth(), line+2);
            /*g.drawLine(0, line+3, image.getWidth(), line+3);
            g.drawLine(0, line+4, image.getWidth(), line+4);*/
        }
        //g.drawLine(0, 3819, image.getWidth(), 3819);
    }


}
