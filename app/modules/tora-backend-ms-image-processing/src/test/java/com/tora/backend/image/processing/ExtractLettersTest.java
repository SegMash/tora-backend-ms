package com.tora.backend.image.processing;

import com.tora.backend.content.helpers.PageCalculations;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.content.managers.core.ToraDataManagerImpl;
import com.tora.backend.content.readers.HumashMamreFileReader;
import com.tora.backend.content.readers.PagesDataReader;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.ToraCharacter;
import com.tora.backend.domain.model.ToraItem;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.objects.Grid;
import com.tora.backend.domain.model.image.objects.LetterInfo;
import com.tora.backend.domain.model.image.objects.Line;
import org.junit.Before;
import org.junit.Test;
import org.opencv.core.Core;
import org.opencv.core.Mat;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.nio.file.Paths;
import java.util.List;

/**
 * Created by SEGEVM on 9/28/2019.
 */

public class ExtractLettersTest {
    //private final static String IMAGE="8.jpg";
    private final static int THRESHOLD = 60;
    private final static float RESIZE_FACTOR=0.3f;
    private final static String BASE_PATH_IMAGES_PATTERN="Maguri/%d.jpg";
    private final static int NUM_OF_LINES=51;
    private final static NosachType NOSACH=NosachType.TEMAN;

    private LineSeperator lineSeperator;
    private ExtractLetters extractLetters;
    private SpaceWidthGetter spaceWidthGetter;
    private ThresholdProcessing thresholdProcessing;
    private RotateProcessing rotateProcessing;
    private ToraDataManager toraDataManager;
    private TagsRemover tagsRemover;
    private BoldThinVerticals boldThinVerticals;
    private ImageProcessing imageProcessing;
    private BufferedImage image;
    private Mat canny;

    //private int PAGES_TO_TEST[]=new int[]{1,3,4,7,11,13,14,15,17,20,24,26,5,21,27,29,30};
    //private int PAGES_TO_TEST[]=new int[]{1,3,4,7,11,13,17,20,25,26};
    private int PAGES_TO_TEST[]=new int[]{103};

    @Before
    public void setUp() throws Exception {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        UserProfileHolder userProfileHolder=new UserProfileHolder();
        userProfileHolder.setNumOfLines(NUM_OF_LINES);
        userProfileHolder.setAverageOfLetterWidth(59);
        userProfileHolder.setCommonFactor(0.24f);
        //userProfileHolder.setDoClassify(true);
        userProfileHolder.setDirtySize(120);
        spaceWidthGetter = new SpaceWidthGetter(userProfileHolder);
        rotateProcessing = new RotateProcessing(userProfileHolder);
        lineSeperator = new LineSeperator(userProfileHolder,rotateProcessing);
        extractLetters = new ExtractLetters(userProfileHolder,lineSeperator,spaceWidthGetter);
        toraDataManager = new ToraDataManagerImpl(
                new HumashMamreFileReader(),
                new PagesDataReader(),
                new PageCalculations(),
                userProfileHolder);
        tagsRemover = new TagsRemover();
        boldThinVerticals = new BoldThinVerticals(userProfileHolder);
        imageProcessing = new ImageProcessing(userProfileHolder,extractLetters,tagsRemover,boldThinVerticals, toraDataManager);

        thresholdProcessing=new ThresholdProcessing(rotateProcessing,imageProcessing,userProfileHolder);
        ((ToraDataManagerImpl)toraDataManager).init();
    }

    @Test
    public void testExtractLines() throws Exception {

        for (int i : PAGES_TO_TEST) {
        //for (int i=3;i<=3;i++) {
            /*if (i==13) {
                continue;
            }*/
            System.out.println("i="+i);
            String imageFileName=String.format(BASE_PATH_IMAGES_PATTERN,i);
            URL res = getClass().getClassLoader().getResource(imageFileName);
            File file = Paths.get(res.toURI()).toFile();
            image = ImageIO.read(file);
            BufferedImage grayImage=thresholdProcessing.getGrayScale(image);
            image=thresholdProcessing.getThresholdImage(grayImage,THRESHOLD,null);
            //Mat ocvImage = OpenCVStaticMethods.convertBufferedImageToMat(img);
            //Mat bwImage= OpenCVStaticMethods.toBlackWhite(ocvImage,THRESHOLD);
            //image=OpenCVStaticMethods.mat2Img(bwImage);
            Page currentPage=toraDataManager.getToraPagesData(NOSACH).get(i);
            image=rotateProcessing.splitRotateAndMergeImage(image,1, 60, NUM_OF_LINES);
            List<Line> lineList=extractLetters.extractLettersProcess(image,currentPage);
            //int countLetters=drawLetters(lineList, currentPage.getPageItemListNoSpaces(),false);
            System.out.println(currentPage.getNumOfLetters());
            /*ocvImage=OpenCVStaticMethods.resizeMat(
                    ocvImage,
                    RESIZE_FACTOR);
            OpenCVStaticMethods.showWaitDestroy(imageFileName,ocvImage);*/
            /*if (countLetters!=currentPage.getNumOfLetters()) {
                //drawLetters(lineList, currentPage.getPageItemListNoSpaces(),true);
                assert(false);
            }*/


        }
    }

    private int drawLetters(List<Line> lineList, List<ToraItem> toraItems, boolean print) {
        Graphics g=image.getGraphics();
        g.setColor(Color.BLACK);
        int count=0;
        for (Line line : lineList) {
            for (Grid grid : line.gridList) {
                for (LetterInfo letterInfo : grid.letterInfoList) {
                    ToraCharacterType toraCharacterType=null;
                    if (count<toraItems.size()) {
                        toraCharacterType = ((ToraCharacter) toraItems.get(count)).getToraCharacterType();
                    }
                    //letterInfo.setToraCharacterType(toraCharacterType);
                    g.drawRect(letterInfo.left,letterInfo.top,letterInfo.xSize,letterInfo.ySize);
                    count++;
                }
                if (print) {
                    grid.printGrid();
                }
            }
        }
        System.out.println(count);
        return count;
    }
}
