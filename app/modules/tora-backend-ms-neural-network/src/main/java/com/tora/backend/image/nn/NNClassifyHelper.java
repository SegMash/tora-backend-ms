package com.tora.backend.image.nn;

import amten.ml.NeuralNetwork;
import amten.ml.matrix.Matrix;
import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.ToraCharacter;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.exceptions.PageNotAlignedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.*;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_WIDTH;

/**
 * Created by SEGEVM on 11/9/2019.
 */
public class NNClassifyHelper {
    private static final int SHOW_LETTERS_IN_GRID_FACTOR=10;
    public static int HE_QUF_BIG_PART=0;
    public static int HE_QUF_SMALL_PART=1;
    public static int NOT_HE_QUF=2;

    private final static Logger logger = LoggerFactory.getLogger(NNClassifyHelper.class);

    public static Matrix buildMatrix(List<ComparableImageData> comparableImageDataList, List<ToraCharacter> toraItemList, Set<ToraCharacterType> lettersFilter, boolean isTrain) {
        return buildMatrix(comparableImageDataList,toraItemList, lettersFilter, isTrain,0,0, ImageAreasEnum.ALL);
    }

    public static Matrix buildMatrix(List<ComparableImageData> comparableImageDataList, List<ToraCharacter> toraItemList, Set<ToraCharacterType> lettersFilter, boolean isTrain, ImageAreasEnum imageAreasEnum) {
        return buildMatrix(comparableImageDataList,toraItemList, lettersFilter, isTrain,0,0, imageAreasEnum);
    }

    public static Matrix buildMatrix(List<ComparableImageData> comparableImageDataList, List<ToraCharacter> toraItemList, Set<ToraCharacterType> lettersFilter, boolean isTrain, int xOffset, int yOffset) {
        return buildMatrix(comparableImageDataList,toraItemList, lettersFilter, isTrain,xOffset,yOffset, ImageAreasEnum.ALL);
    }

    public static Matrix buildMatrix(List<ComparableImageData> comparableImageDataList, List<ToraCharacter> toraItemList, Set<ToraCharacterType> lettersFilter, boolean isTrain, int xOffset, int yOffset, ImageAreasEnum imageAreasEnum) {
        List<int[]> lettersList=new ArrayList<>();
        int startX=getStartX(imageAreasEnum);
        int startY=getStartY(imageAreasEnum);
        int endX=getEndX(imageAreasEnum);
        int endY=getEndY(imageAreasEnum);
        int width=(endX-startX);
        int height=(endY-startY);
        int numOfColls=(height * width)+2;

        Map<Integer,Integer> letterNumClassNumMap=new HashMap<>();
        int classIdx=0;
        if (!CommonMethods.isEmpty(lettersFilter)) {
            for (ToraCharacterType letterNum : lettersFilter) {
                letterNumClassNumMap.put(letterNum.getLetterIndex(), classIdx);
                classIdx++;
            }
        }

        int printJump=comparableImageDataList.size()/10;
        int step=0;
        int itemIdx=0;
        for (int idx=0;idx<comparableImageDataList.size();idx++) {
            ComparableImageData comparableImageData=comparableImageDataList.get(idx);
            if (comparableImageData.isIgnoreTrain() && isTrain) {
                continue;
            }
            /*if (printJump>0) {
                CommonMethods.logProgress(logger, step++, printJump, comparableImageDataList.size());
            }*/
            ToraCharacter toraCharacter=(toraItemList!=null && itemIdx<toraItemList.size())?((ToraCharacter)toraItemList.get(itemIdx)):null;
            ToraCharacterType toraCharacterType=toraCharacter!=null?toraCharacter.getToraCharacterType():null;
            BufferedImage image=comparableImageData.getImage();
            if (toraCharacter!=null && toraCharacter.isSmall()) {
                BufferedImage croppedImage=autoCropSmallImage(image);
                Image scaleImage = croppedImage.getScaledInstance(COMPARABLE_IMAGE_WIDTH,COMPARABLE_IMAGE_HEIGHT,Image.SCALE_SMOOTH);
                image=new BufferedImage(COMPARABLE_IMAGE_WIDTH,COMPARABLE_IMAGE_HEIGHT, BufferedImage.TYPE_BYTE_BINARY);
                image.getGraphics().drawImage(scaleImage,0,0,null);
            }


            //int[] letterPixels=new int[numOfColls];
            //letterPixels[0]=comparableImageData.getPsn();
            if (toraCharacterType!=null) {
                //letterPixels[1] = toraCharacterType.getLetterIndex();
                //אם מתאמנים ויש 2 חלקים אזי בהחרח החלק התחתון שייך לה/ק
                if (isTrain) {
                    //logger.info(toraCharacterType.toString());
                    if (toraCharacterType.equals(ToraCharacterType.HE) || toraCharacterType.equals(ToraCharacterType.QOF)) {
                        if (CommonMethods.isEmpty(comparableImageData.getLetterIndications()) || comparableImageData.getLetterIndications().get(0).getLetters().length < 2) {
                            throw new PageNotAlignedException(comparableImageData.getPsn(),"Page is not good for training! letters are not aligned with original text!");
                        }
                        //אם אנחנו באות ה/ק אזי קח את התו המאוחד של שני החלקים
                        image = comparableImageData.getLetterIndications().get(0).getComparableImageDataList().get(0).getImage();
                        idx++;
                    } else { //אם יש אות מפוצלת שהיא לא ה/ק ברמת של וודאות למפוצלת - חפיפה בתוך השורה של מעל 0.8
                        if (!CommonMethods.isEmpty(comparableImageData.getLetterIndications())) {
                            for (LetterIndication letterIndication : comparableImageData.getLetterIndications()) {
                                if (letterIndication.getCommonPercent()>=0.8) {
                                    image=letterIndication.getComparableImageDataList().get(0).getImage();
                                    idx++;
                                    break;
                                }
                            }
                        }
                    }
                }
            } else {
                if (isTrain) {
                    throw new PageNotAlignedException(comparableImageData.getPsn(),"Page is not good for training! letters are not aligned with original text!");
                } else {
                    //letterPixels[1] = -1; //it doesn't matter
                }
            }

            image=image.getSubimage(startX,startY,width,height);

            if (lettersFilter==null || (toraCharacterType!=null && lettersFilter.contains(toraCharacterType))) {
                addLetter(
                        lettersList,
                        image,
                        numOfColls,
                        comparableImageData.getPsn(),
                        toraCharacterType != null ? toraCharacterType.getLetterIndex() : -1,
                        xOffset,
                        yOffset,
                        letterNumClassNumMap
                );
            }

            itemIdx++;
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

    private static BufferedImage autoCropSmallImage(BufferedImage bufferedImage) {
        int minX=Integer.MAX_VALUE;
        int maxX=Integer.MIN_VALUE;
        int minY=Integer.MAX_VALUE;
        int maxY=Integer.MIN_VALUE;
        int black = Color.BLACK.getRGB();
        for (int py = 0; py < bufferedImage.getHeight(); py++) {
            for (int px = 0; px < bufferedImage.getWidth(); px++) {
                if (bufferedImage.getRGB(px,py)==black) {
                    if (minX>px) {
                        minX=px;
                    }
                    if (maxX<px) {
                        maxX=px;
                    }
                    if (minY>py) {
                        minY=py;
                    }
                    if (maxY<py) {
                        maxY=py;
                    }
                }
            }
        }
        int padUp=minY/2;
        int padDown=(COMPARABLE_IMAGE_HEIGHT-maxY)/2;
        return bufferedImage.getSubimage(minX, minY-padUp, (maxX-minX+1), (maxY-minY+1)+padDown);
    }

    private static void addLetter(List<int[]> lettersList,BufferedImage bufferedImage, int numOfColls, int psn, int letterIndexType, int xOffset, int yOffset, Map<Integer,Integer> letterNumClassNumMap) {

         //עמודה נוספת למספר דף המקורי ועוד עמודה למספר האות הנכונה

        int[] letterPixels=new int[numOfColls];
        letterPixels[0]=psn;
        if (!CommonMethods.isEmpty(letterNumClassNumMap)) {
            letterPixels[1] = letterNumClassNumMap.get(letterIndexType);
        } else {
            letterPixels[1] = letterIndexType;
        }

        for (int py = 0; py < bufferedImage.getHeight(); py++) {
            for (int px = 0; px < bufferedImage.getWidth(); px++) {
                int idx = 2 + py * bufferedImage.getWidth() + px;
                letterPixels[idx] = 0;
            }
        }

        if (yOffset>=0) {
            if (xOffset>=0) {
                for (int py = yOffset; py < bufferedImage.getHeight(); py++) {
                    for (int px = xOffset; px < bufferedImage.getWidth(); px++) {
                        int idx = 2 + py * bufferedImage.getWidth() + px;
                        letterPixels[idx] = new Color(bufferedImage.getRGB(px - xOffset, py - yOffset)).getRed() > 0 ? 0 : 1;
                    }
                }
            } else {
                for (int py = yOffset; py < bufferedImage.getHeight(); py++) {
                    for (int px = 0; px < bufferedImage.getWidth()+xOffset; px++) {
                        int idx = 2 + py * bufferedImage.getWidth() + px;
                        letterPixels[idx] = new Color(bufferedImage.getRGB(px - xOffset, py - yOffset)).getRed() > 0 ? 0 : 1;
                    }
                }
            }
        } else {
            if (xOffset>=0) {
                for (int py = 0; py < bufferedImage.getHeight() + yOffset; py++) {
                    for (int px = xOffset; px < bufferedImage.getWidth(); px++) {
                        int idx = 2 + py * bufferedImage.getWidth() + px;
                        letterPixels[idx] = new Color(bufferedImage.getRGB(px - xOffset, py - yOffset)).getRed() > 0 ? 0 : 1;
                    }
                }
            } else {
                for (int py = 0; py < bufferedImage.getHeight() + yOffset; py++) {
                    for (int px = 0; px < bufferedImage.getWidth() + xOffset; px++) {
                        int idx = 2 + py * bufferedImage.getWidth() + px;
                        letterPixels[idx] = new Color(bufferedImage.getRGB(px - xOffset, py - yOffset)).getRed() > 0 ? 0 : 1;
                    }
                }
            }
        }
        lettersList.add(letterPixels);
    }

    private static int getStartX(ImageAreasEnum imageAreasEnum) {
        switch (imageAreasEnum) {
            case ALL:
            case UPPER_LEFT:
            case CENTER_LEFT:
            case BOTTOM_LEFT:
                return 0;
            case UPPER_CENTER:
            case CENTER_CENTER:
            case BOTTOM_CENTER:
                return COMPARABLE_IMAGE_WIDTH/3;
            case BOTTOM_2_RIGHT:
                return COMPARABLE_IMAGE_WIDTH/2;
            default:
                return COMPARABLE_IMAGE_WIDTH*2/3;
        }
    }

    private static int getEndX(ImageAreasEnum imageAreasEnum) {
        switch (imageAreasEnum) {
            case UPPER_LEFT:
            case CENTER_LEFT:
            case BOTTOM_LEFT:
                return COMPARABLE_IMAGE_WIDTH/3;
            case UPPER_CENTER:
            case CENTER_CENTER:
            case BOTTOM_CENTER:
                return COMPARABLE_IMAGE_WIDTH*2/3;
            default:
                return COMPARABLE_IMAGE_WIDTH;
        }
    }

    private static int getStartY(ImageAreasEnum imageAreasEnum) {
        switch (imageAreasEnum) {
            case ALL:
            case UPPER_CENTER:
            case UPPER_LEFT:
            case UPPER_RIGHT:
                return 0;
            case CENTER_CENTER:
            case CENTER_LEFT:
            case CENTER_RIGHT:
                return COMPARABLE_IMAGE_HEIGHT/3;
            case BOTTOM_2_RIGHT:
                return COMPARABLE_IMAGE_HEIGHT/2;
            default:
                return COMPARABLE_IMAGE_HEIGHT*2/3;
        }
    }

    private static int getEndY(ImageAreasEnum imageAreasEnum) {
        switch (imageAreasEnum) {
            case UPPER_CENTER:
            case UPPER_LEFT:
            case UPPER_RIGHT:
                return COMPARABLE_IMAGE_HEIGHT/3;
            case CENTER_CENTER:
            case CENTER_LEFT:
            case CENTER_RIGHT:
                return COMPARABLE_IMAGE_HEIGHT*2/3;
            default:
                return COMPARABLE_IMAGE_HEIGHT;
        }
    }

    public static BufferedImage getGridWordImage(ComparableImageData comparableImageData, ImageHolder imageHolder, int letterAvgWidth) {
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

        //Get SubImage and copy into new BufferedImage
        BufferedImage newSubImage = new BufferedImage(w,h, BufferedImage.TYPE_BYTE_BINARY);
        newSubImage.getGraphics().setColor(Color.WHITE);
        newSubImage.getGraphics().fillRect(0, 0, w, h);
        BufferedImage subImage=image.getSubimage(x,y,w,h);
        newSubImage.getGraphics().drawImage(subImage, 0, 0, null);
        int invertStart=comparableImageData.getxLeft()/scale-x;
        int indexWidth=comparableImageData.getWidth()/scale;
        invertImage(newSubImage,invertStart,indexWidth,0,newSubImage.getHeight());
        return newSubImage;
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


    public static double[][] getFirstThreePredictedClasses(NeuralNetwork nn, Matrix x) throws Exception {
        Matrix y = nn.getPredictions(x);
        double[][] predictedClasses = new double[x.numRows()][27];


        for(int row = 0; row < y.numRows(); ++row) {
            for(int col = 0; col < y.numColumns(); ++col) {
                predictedClasses[row][col] = y.get(row, col);
            }
        }
        return predictedClasses;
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
