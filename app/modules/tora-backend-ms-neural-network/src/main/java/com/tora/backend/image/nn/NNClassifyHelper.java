package com.tora.backend.image.nn;

import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import org.apache.tomcat.util.codec.binary.Base64;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_WIDTH;

/**
 * Created by SEGEVM on 11/9/2019.
 */
public class NNClassifyHelper {
    private static int numOfColls=COMPARABLE_IMAGE_HEIGHT * COMPARABLE_IMAGE_WIDTH+2; //עמודה נוספת למספר דף המקורי ועוד עמודה למספר האות הנכונה
    private static final int SHOW_LETTERS_IN_GRID_FACTOR=10;
    public static int HE_QUF_BIG_PART=0;
    public static int HE_QUF_SMALL_PART=1;
    public static int NOT_HE_QUF=2;

    public static Matrix buildMatrix(List<ComparableImageData> comparableImageDataList, boolean isTrain) {
        List<int[]> lettersList=new ArrayList<>();
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            if (comparableImageData.isIgnoreTrain() && isTrain) {
                continue;
            }
            ToraCharacterType toraCharacterType=comparableImageData.getRepresentCharacter();
            BufferedImage image=comparableImageData.getImage();
            int[] letterPixels=new int[numOfColls];
            letterPixels[0]=comparableImageData.getPsn();
            if (toraCharacterType!=null) {
                letterPixels[1] = toraCharacterType.getLetterIndex();
                //אם מתאמנים ויש 2 חלקים אזי בהחרח החלק התחתון שייך לה/ק
                if (isTrain) {
                    if ((toraCharacterType.equals(ToraCharacterType.HE) || toraCharacterType.equals(ToraCharacterType.QOF))
                            && !CommonMethods.isEmpty(comparableImageData.getLetterIndications())
                            && !CommonMethods.isEmpty(comparableImageData.getLetterIndications().get(0).getComparableImageDataList())) {
                        if (comparableImageData.getLetterIndications().size() < 2) {
                            throw new RuntimeException("Page is not good for training! letters are not aligned with original text!");
                        }
                        //אם זו האות ה/ק אזי שמור רק את החלק הקטן של האות (החלק העליון צריך להיות כמו ד/ר
                        image = comparableImageData.getLetterIndications().get(1).getComparableImageDataList().get(0).getImage();
                    }
                }
            } else {
                if (isTrain) {
                    throw new RuntimeException("Page is not good for training! He/Quf letters are not aligned with original text!");
                } else {
                    letterPixels[1] = -1; //it doesn't matter
                }
            }
            for (int py=0;py<COMPARABLE_IMAGE_HEIGHT;py++) {
                for (int px=0;px<COMPARABLE_IMAGE_WIDTH;px++) {
                    int idx=2+py*COMPARABLE_IMAGE_WIDTH+px;
                    letterPixels[idx]=new Color(image.getRGB(px,py)).getRed()>0?0:1;
                }
            }
            lettersList.add(letterPixels);
        }
        Matrix matrix=new Matrix(lettersList.size(),numOfColls);
        for (int row=0;row<lettersList.size();row++) {
            int[] letters=lettersList.get(row);
            for (int col=0;col<numOfColls;col++) {
                matrix.set(row,col,letters[col]);
            }
        }
        return matrix;
    }


    public static Matrix buildHeKufMatrix(List<ComparableImageData> comparableImageDataList, boolean isTrain) {
        List<int[]> lettersList=new ArrayList<>();
        List<HeQufImage> heQufImages=new ArrayList<>();
        for (ComparableImageData comparableImageData : comparableImageDataList) {
            if (comparableImageData.isIgnoreTrain() && isTrain) {
                continue;
            }
            ToraCharacterType toraCharacterType = comparableImageData.getRepresentCharacter();
            BufferedImage image;

            if ((toraCharacterType.equals(ToraCharacterType.HE) || toraCharacterType.equals(ToraCharacterType.QOF))
                    && !CommonMethods.isEmpty(comparableImageData.getLetterIndications())
                    && !CommonMethods.isEmpty(comparableImageData.getLetterIndications().get(0).getComparableImageDataList())) {

                image = comparableImageData.getLetterIndications().get(0).getComparableImageDataList().get(0).getImage();
                heQufImages.add(new HeQufImage(image, HE_QUF_BIG_PART));

                image = comparableImageData.getLetterIndications().get(1).getComparableImageDataList().get(0).getImage();
                heQufImages.add(new HeQufImage(image, HE_QUF_SMALL_PART));
            } else {
                if (!ToraCharacterType.DALET.equals(toraCharacterType) && !ToraCharacterType.RESH.equals(toraCharacterType)) {
                    image = comparableImageData.getImage();
                    heQufImages.add(new HeQufImage(image, NOT_HE_QUF));
                }
            }
        }
        for (HeQufImage heQufImage : heQufImages) {
            int[] letterPixels=new int[numOfColls];
            letterPixels[0] = heQufImage.type;
            for (int py=0;py<COMPARABLE_IMAGE_HEIGHT;py++) {
                for (int px=0;px<COMPARABLE_IMAGE_WIDTH;px++) {
                    int idx=1+py*COMPARABLE_IMAGE_WIDTH+px;
                    letterPixels[idx]=new Color(heQufImage.image.getRGB(px,py)).getRed()>0?0:1;
                }
            }
            lettersList.add(letterPixels);
        }
        Matrix matrix=new Matrix(lettersList.size(),numOfColls);
        for (int row=0;row<lettersList.size();row++) {
            int[] letters=lettersList.get(row);
            for (int col=0;col<numOfColls;col++) {
                matrix.set(row,col,letters[col]);
            }
        }
        return matrix;
    }


    public static String getGridWordImageAsString(ComparableImageData comparableImageData, ImageHolder imageHolder, int letterAvgWidth) {
        BufferedImage image=imageHolder.getImage();
        int scale=imageHolder.getScale();
        int w=letterAvgWidth/scale*SHOW_LETTERS_IN_GRID_FACTOR;
        int x=comparableImageData.getxLeft()/ scale-w/2;
        if (x<0) {
            x=0;
        }
        if (x+w>image.getWidth()) {
            w=image.getWidth()-x;
        }
        int y=comparableImageData.getGridTop()/ scale;


        //int w=(comparableImageData.getGridRight()-comparableImageData.getGridLeft()+1)/ scale;
        int h=(comparableImageData.getGridBottom()-comparableImageData.getGridTop()+1)/scale;
        BufferedImage subImage=image.getSubimage(x,y,w,h);
        int invertStart=comparableImageData.getxLeft()/scale-x;
        int indexWidth=comparableImageData.getWidth()/scale;
        invertImage(subImage,invertStart,indexWidth,0,subImage.getHeight());
        /*
        Mat mat= OpenCVStaticMethods.img2Mat(subImage);

        int colEnd=subX+subH>mat.cols()-1?mat.cols()-1:subX+subH;
        Mat subMat=mat.submat(0,mat.rows()-1,subX,colEnd);
        Core.bitwise_not(subMat,subMat);

        //Core.bitwise_not(mat,mat);
        //mat.submat(mat.rows()/3,mat.rows()*2/3,0,mat.cols()-1).inv();
        subImage=OpenCVStaticMethods.mat2Img(mat);
        */

        ByteArrayOutputStream bos=new ByteArrayOutputStream();
        try {
            ImageIO.write(subImage, "png", bos);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
        return new String(Base64.encodeBase64(bos.toByteArray()));
    }

    private static void invertImage(BufferedImage image, int x, int w,int y, int h) {
        int black=Color.BLACK.getRGB();
        int white=Color.WHITE.getRGB();
        for (int px=x;px<image.getWidth() && px<x+w ;px++) {
            for (int py=y;py<image.getHeight() && py<y+h ;py++) {
                if (image.getRGB(px,py)==black) {
                    image.setRGB(px,py,white);
                } else {
                    image.setRGB(px,py,black);
                }
            }
        }
    }


    private static class HeQufImage {
        BufferedImage image;
        int type;

        public HeQufImage(BufferedImage image, int type) {
            this.image = image;
            this.type = type;
        }
    }
}
