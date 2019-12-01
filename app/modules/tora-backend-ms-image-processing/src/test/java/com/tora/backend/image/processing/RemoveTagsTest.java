package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.image.opencv.OpenCVStaticMethods;
import org.junit.Before;
import org.junit.Test;
import org.opencv.core.Core;
import org.opencv.core.Mat;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.io.File;
import java.net.URL;
import java.nio.file.Paths;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 10/2/2019.
 */
public class RemoveTagsTest {
    private final static String imageFileName="HeTag.jpg";
    private final static float RESIZE_FACTOR=3f;

    @Before
    public void setUp() throws Exception {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        UserProfileHolder userProfileHolder=new UserProfileHolder();
        userProfileHolder.setNumOfLines(28);
    }

    @Test
    public void testRemoveTags() throws Exception {

        URL res = getClass().getClassLoader().getResource(imageFileName);
        File file = Paths.get(res.toURI()).toFile();
        BufferedImage image = ImageIO.read(file);
        Mat ocvImage = OpenCVStaticMethods.convertBufferedImageToMat(image);
        ocvImage = OpenCVStaticMethods.toBlackWhite(ocvImage,115);
        image = OpenCVStaticMethods.mat2Img(ocvImage);

        int tagStart=-1,tagEnd=-1;
        for (int y=0;y<image.getHeight();y++) {
            int[] pixels = new int[image.getWidth()];
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            System.out.println(countBlacks(pixels));
            int blacks=countBlacks(pixels);
            if (blacks<4 && blacks>0) {
                if (tagStart==-1) {
                    tagStart=y;
                } else {
                    tagEnd=y;
                }
            } else if (blacks>=4) {
                break;
            }
        }
        if (tagEnd-tagStart>4) {
            BufferedImage result = new BufferedImage(
                    image.getWidth(),
                    image.getHeight(),
                    BufferedImage.TYPE_BYTE_BINARY);
            WritableRaster rasterTarget = result.getRaster();
            int[] pixels = new int[image.getWidth()];
            for (int y=0;y<image.getHeight();y++) {
                if (y >= tagStart && y <= tagEnd) {
                    result.getGraphics().drawLine(0,y,image.getWidth(),y);
                } else {
                    image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
                    rasterTarget.setPixels(0, y, image.getWidth(), 1, pixels);
                }

            }
            image = result;

        }



        //ocvImage = OpenCVStaticMethods.convertBufferedImageToMat(image);
        //ocvImage = OpenCVStaticMethods.toBlackWhite(ocvImage,115);
        ocvImage=OpenCVStaticMethods.resizeMat(
                OpenCVStaticMethods.img2Mat(image),
                10);
        OpenCVStaticMethods.showWaitDestroy(imageFileName,ocvImage);

        //Imgproc.filter2D(ocvImage,ocvImage,ocvImage.depth(),ones);
        /*ocvImage=OpenCVStaticMethods.resizeMat(
                ocvImage,
                RESIZE_FACTOR);*/
        //OpenCVStaticMethods.showWaitDestroy(imageFileName,ocvImage);

    }

}
