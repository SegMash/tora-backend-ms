package com.tora.backend.image.processing;

import com.tora.backend.content.helpers.PageCalculations;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.content.managers.core.ToraDataManagerImpl;
import com.tora.backend.content.readers.HumashMamreFileReader;
import com.tora.backend.content.readers.PagesDataReader;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.image.ImageMetadata;
import com.tora.backend.image.opencv.OpenCVStaticMethods;
import org.junit.Before;
import org.junit.Test;
import org.opencv.core.Core;
import org.opencv.core.Mat;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Paths;
import java.util.List;

/**
 * Created by SEGEVM on 9/28/2019.
 */

public class ImageProcessingTest {
    //private final static String IMAGE="8.jpg";
    private final static int THRESHOLD = 75;
    private final static float RESIZE_FACTOR=3f;
    private final static String BASE_PATH_IMAGES_PATTERN="%d.jpg";
    private final static int NUM_OF_LINES=28;
    private final static NosachType NOSACH=NosachType.MEGILA_TEMAN;

    private LineSeperator lineSeperator;
    private ExtractLetters extractLetters;
    private ThresholdProcessing thresholdProcessing;
    private SpaceWidthGetter spaceWidthGetter;
    private RotateProcessing rotateProcessing;
    private ToraDataManager toraDataManager;
    private ImageProcessing imageProcessing;
    private TagsRemover tagsRemover;
    private BoldThinVerticals boldThinVerticals;
    private BufferedImage image;
    private Mat canny;


    @Before
    public void setUp() throws Exception {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        UserProfileHolder userProfileHolder=new UserProfileHolder();
        userProfileHolder.setNumOfLines(NUM_OF_LINES);
        userProfileHolder.setMaxOfLetterHeight(115);
        userProfileHolder.setAverageOfLetterWidth(41);
        userProfileHolder.setDirtySize(90);
        //userProfileHolder.setDoClassify(true);
        userProfileHolder.setCommonFactor(0.24f);

        userProfileHolder.setNosachType(NosachType.TEMAN);
        spaceWidthGetter = new SpaceWidthGetter(userProfileHolder);
        rotateProcessing = new RotateProcessing(userProfileHolder);
        lineSeperator = new LineSeperator(userProfileHolder,rotateProcessing);
        extractLetters = new ExtractLetters(userProfileHolder,lineSeperator,spaceWidthGetter);
        tagsRemover = new TagsRemover();
        boldThinVerticals = new BoldThinVerticals(userProfileHolder);
        toraDataManager = new ToraDataManagerImpl(
                new HumashMamreFileReader(),
                new PagesDataReader(),
                new PageCalculations(),
                userProfileHolder);
        imageProcessing = new ImageProcessing(userProfileHolder,extractLetters,tagsRemover,boldThinVerticals,toraDataManager);
        ((ToraDataManagerImpl)toraDataManager).init();
        thresholdProcessing=new ThresholdProcessing(rotateProcessing,imageProcessing,userProfileHolder);
    }

    @Test
    public void testGetComparableImages() throws Exception {

        for (int i=12;i<=12;i++) {
        //for (int i=1;i<=16;i++) {
            if (i==13) {
                continue;
            }
            System.out.println("i="+i);
            String imageFileName=String.format(BASE_PATH_IMAGES_PATTERN,i);
            URL res = getClass().getClassLoader().getResource(imageFileName);
            File file = Paths.get(res.toURI()).toFile();
            image = ImageIO.read(file);
            BufferedImage grayImage=thresholdProcessing.getGrayScale(image);
            image=thresholdProcessing.getThresholdImage(grayImage,THRESHOLD);
            Page currentPage=toraDataManager.getToraPagesData(NOSACH).get(i);

            image=rotateProcessing.splitRotateAndMergeImage(image,1, 60, NUM_OF_LINES);
            ImageMetadata imageMetadata=new ImageMetadata(NOSACH,i);
            List<ComparableImageData> comparableImageDataList=imageProcessing.getComparableLetters(image,imageMetadata,false,false);
            int count=0;
            for (ComparableImageData comparableImageData : comparableImageDataList) {
                count++;
                if (count>595) {
                    //System.out.println(comparableImageData.getRepresentCharacter());
                    //System.out.println(count);
                    //System.out.println(comparableImageData.getImage().getWidth());
                    //System.out.println(comparableImageData.getImage().getHeight());
                    showImage(comparableImageData.getImage());
                }
            }
            /*ocvImage=OpenCVStaticMethods.resizeMat(
                    ocvImage,
                    RESIZE_FACTOR);
            OpenCVStaticMethods.showWaitDestroy(imageFileName,ocvImage);*/
        }
    }

    private void showImage(BufferedImage image) {
        Mat ocvImage=OpenCVStaticMethods.resizeMat(
                OpenCVStaticMethods.img2Mat(image),
                RESIZE_FACTOR);
        OpenCVStaticMethods.showWaitDestroy("image",ocvImage);
    }

}
