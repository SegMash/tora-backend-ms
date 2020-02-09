package com.tora.backend.image.processing;

import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.ComparableImageData;
import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.image.objects.Grid;
import com.tora.backend.domain.model.image.objects.LetterInfo;
import com.tora.backend.domain.model.image.objects.Line;
import com.tora.backend.domain.response.LetterPlaceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.WritableRaster;
import java.util.LinkedList;
import java.util.List;

import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_HEIGHT;
import static com.tora.backend.common.profiles.ImageProcessingConstants.COMPARABLE_IMAGE_WIDTH;
import static com.tora.backend.image.processing.ImageHelper.countBlacks;


/**
 * Created by SEGEVM on 7/4/2019.
 */
@Component
public class ImageProcessing {
    private final UserProfileHolder userProfileHolder;
    private final ExtractLetters extractLetters;
    private final TagsRemover tagsRemover;
    private final BoldThinVerticals boldThinVerticals;
    private final ToraDataManager toraDataManager;

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public ImageProcessing(final UserProfileHolder userProfileHolder,
                           final ExtractLetters extractLetters,
                           final TagsRemover tagsRemover,
                           final BoldThinVerticals boldThinVerticals,
                           final ToraDataManager toraDataManager) {
        //System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        this.userProfileHolder=userProfileHolder;
        this.extractLetters=extractLetters;
        this.tagsRemover=tagsRemover;
        this.boldThinVerticals=boldThinVerticals;
        this.toraDataManager=toraDataManager;
    }

    public List<ComparableImageData> getComparableLetters(BufferedImage image, Page currentPage, boolean drawGrid, boolean fixBadWords) {
        List<Line> lineList=extractLetters.extractLettersProcess(image,currentPage);
        if (lineList==null) {
            return null;
        }
        List<ComparableImageData> comparableImageDataList = new LinkedList<>();
        //Queue<ToraItem> queue=new LinkedList<>(currentPage.getPageItemList());
        int maxLetterHeight = Integer.MIN_VALUE;
        int letterIdxInPage=0;
        for (Line line : lineList) {
            for (Grid grid : line.gridList) {
                for (LetterInfo letterInfo : grid.letterInfoList) {
                    /*while (queue.peek() instanceof ToraSpace) {
                        queue.poll();
                    }
                    if (!queue.isEmpty()) {
                        ToraItem toraItem = queue.poll();
                        ToraCharacter toraCharacter = (ToraCharacter) toraItem;
                        letterInfo.setToraCharacterType(toraCharacter.getToraCharacterType());
                    }*/
                    letterInfo.letterIdxInPage = letterIdxInPage++;
                    grid.numOfLettersInCorrectWord++;
                    if (userProfileHolder.getUserProfile().isToRemoveTags()) { // && isTagLetter(letterInfo)) {
                        tagsRemover.removeTagsFromGrid(grid, letterInfo);
                    }
                    if (maxLetterHeight<letterInfo.ySize) {
                        maxLetterHeight=letterInfo.ySize;
                    }
                }
            }
        }



        int sumOfLetterWidth=0;
        int letterWidthIdx=0;
        //int tagWidth=userProfileHolder.getUserProfile().getTagWidth();

        int averageOfLetterWidth=userProfileHolder.getUserProfile().getAverageOfLetterWidth();
        int maxOfLetterHeight=userProfileHolder.getUserProfile().getMaxOfLetterHeight();
        boolean calcAverageWidth=averageOfLetterWidth==0?true:false;
        boolean calcAverageHeight=maxOfLetterHeight==0?true:false;
        if (calcAverageHeight) {
            userProfileHolder.setMaxOfLetterHeight(maxLetterHeight);
        } else {
            maxLetterHeight=userProfileHolder.getUserProfile().getMaxOfLetterHeight();
        }

        for (Line line : lineList) {
            /*maxLetterHeight=0;
            for (Grid grid : line.gridList) {
                for (LetterInfo letterInfo : grid.letterInfoList) {
                    if (maxLetterHeight<letterInfo.ySize) {
                        maxLetterHeight=letterInfo.ySize;
                    }
                }
            }
            logger.info(String.format("Line #%d     maxLetterHeight: %d",line.lineNumber,maxLetterHeight));*/

            //Step1: Find min & max values
            int minDistanceFromUpInLine = Integer.MAX_VALUE;
            int minDistanceFromDownInLine = Integer.MAX_VALUE;
            //int maxWidthLeterInLine=Integer.MIN_VALUE;
            for (Grid grid : line.gridList) {
                for (LetterInfo letterInfo : grid.letterInfoList) {
                    //populate the letter that should be



                    if (minDistanceFromUpInLine > letterInfo.top - grid.yTop) {
                        minDistanceFromUpInLine = letterInfo.top - grid.yTop;
                    }
                    if (minDistanceFromDownInLine > grid.yBottom - letterInfo.bottom) {
                        minDistanceFromDownInLine = grid.yBottom - letterInfo.bottom;
                    }
                    /*if (!isLDHRT(letterInfo) && calcAverageWidth) { //these letters can be longer as usual! (לדהר"ת)*/
                    if (calcAverageWidth) {
                        sumOfLetterWidth += letterInfo.xSize;
                        letterWidthIdx++;
                    }
                }
            }
            if (calcAverageWidth) {
                averageOfLetterWidth = sumOfLetterWidth / letterWidthIdx;
                userProfileHolder.setAverageOfLetterWidth(averageOfLetterWidth);
            }
            int heightOfLetter=line.yBottom-line.yTop;
            for (Grid grid : line.gridList) {
                if (drawGrid || userProfileHolder.getUserProfile().isDebug()) {
                    grid.printGrid();
                }
                for (LetterInfo letterInfo : grid.letterInfoList) {
                    BufferedImage imgLetter=getImageLetterFromLetterInfo(image, line, grid, letterInfo, heightOfLetter, maxLetterHeight, averageOfLetterWidth, true);

                    ComparableImageData comparableImageData=getComparableImageData(image, imgLetter, line, grid, letterInfo, currentPage, heightOfLetter, maxLetterHeight, averageOfLetterWidth);

                    comparableImageDataList.add(comparableImageData);


                }
            }
        }
        //System.exit(0);
        return comparableImageDataList;
    }

    private BufferedImage getImageLetterFromLetterInfo(BufferedImage image, Line line, Grid grid, LetterInfo letterInfo, int heightOfLetter, int maxLetterHeight, int averageOfLetterWidth, boolean scaleLDRT) {
        int placeY=letterInfo.top-line.yTop;
        if (letterInfo.top<line.yTop) {
            heightOfLetter+=line.yTop-letterInfo.top;
            placeY=0;
        }
        if (letterInfo.bottom>line.yBottom) {
            heightOfLetter+=letterInfo.bottom-line.yBottom;
        }

        if (heightOfLetter<letterInfo.ySize) {
            heightOfLetter=letterInfo.ySize;
        }
        int gapToMax=(maxLetterHeight-heightOfLetter);
        gapToMax*=0.3;
        heightOfLetter+=gapToMax;
        BufferedImage imgLetter=new BufferedImage(averageOfLetterWidth, heightOfLetter, BufferedImage.TYPE_BYTE_BINARY);
        imgLetter.getGraphics().setColor(Color.WHITE);
        imgLetter.getGraphics().fillRect(0,0,averageOfLetterWidth, heightOfLetter);

        BufferedImage getSubImage=image.getSubimage(letterInfo.left,letterInfo.top,letterInfo.xSize,letterInfo.ySize);
        BufferedImage subImage=new BufferedImage(getSubImage.getWidth(),heightOfLetter,BufferedImage.TYPE_BYTE_BINARY);
        subImage.getGraphics().setColor(Color.WHITE);
        subImage.getGraphics().fillRect(0,0,getSubImage.getWidth(), heightOfLetter);
        subImage.getGraphics().drawImage(getSubImage,0,placeY,null);
        cleanNotRelatedPoints(subImage,grid,letterInfo,placeY);
        if (letterInfo.xSize>averageOfLetterWidth) { //לדהרת
            if (letterInfo.xSize<=averageOfLetterWidth*2 || !scaleLDRT) {
                //Shrink the letter
                int widthOfHalf = averageOfLetterWidth / 2;
                int shrinkHalfFactor = 2;
                Image subImageLeft = subImage.getSubimage(0, 0, letterInfo.xSize / shrinkHalfFactor, heightOfLetter);
                Image subImageRight = subImage.getSubimage((letterInfo.xSize / shrinkHalfFactor), 0, letterInfo.xSize - (letterInfo.xSize / shrinkHalfFactor), heightOfLetter);
                subImageLeft = subImageLeft.getScaledInstance(widthOfHalf - 2, heightOfLetter, Image.SCALE_SMOOTH);
                subImageRight = subImageRight.getScaledInstance(widthOfHalf - 2, heightOfLetter, Image.SCALE_SMOOTH);
                imgLetter.getGraphics().drawImage(subImageLeft, 2, 0, null);
                imgLetter.getGraphics().drawImage(subImageRight, subImageLeft.getWidth(null) + 2, 0, null);
            } else {
                imgLetter = boldThinVerticals.scaleLDRT(subImage,letterInfo);
            }
        } else { //אם האות רזה יותר - יש להציב את האות במרכז
            int placeX=(averageOfLetterWidth-letterInfo.xSize)/2;
            imgLetter.getGraphics().drawImage(subImage,placeX,0,null);
        }
        //Copy the letter to 21X28
        Image comparableImgLetter=imgLetter.getScaledInstance(COMPARABLE_IMAGE_WIDTH,COMPARABLE_IMAGE_HEIGHT,Image.SCALE_SMOOTH);
        imgLetter=new BufferedImage(COMPARABLE_IMAGE_WIDTH, COMPARABLE_IMAGE_HEIGHT, BufferedImage.TYPE_BYTE_BINARY);
        imgLetter.getGraphics().drawImage(comparableImgLetter,0,0,null);
        return imgLetter;
    }

    private ComparableImageData getComparableImageData(BufferedImage image, BufferedImage imgLetter, Line line, Grid grid, LetterInfo letterInfo,Page currentPage, int heightOfLetter, int maxLetterHeight, int averageOfLetterWidth) {
        ComparableImageData comparableImageData=new ComparableImageData();
        comparableImageData.setImage(imgLetter);
        //comparableImageData.setRepresentCharacter(letterInfo.getToraCharacterType());
        comparableImageData.setIgnoreTrain(grid.ignoreTrain);
        comparableImageData.setItemIdxInPage(letterInfo.letterIdxInPage);
        //System.out.println(letterInfo.letterIdxInPage+" "+letterInfo.getToraCharacterType().toString());
        comparableImageData.setxLeft(letterInfo.left);
        comparableImageData.setyTop(letterInfo.top);
        comparableImageData.setWidth(letterInfo.right-letterInfo.left+1);
        comparableImageData.setHeight(letterInfo.bottom-letterInfo.top+1);
        comparableImageData.setPsn(currentPage.getPageIndex());
        comparableImageData.setLineNum(line.lineNumber+1);
        //Save Grid information
        comparableImageData.setGridLeft(grid.xLeft);
        comparableImageData.setGridRight(grid.xRight);
        comparableImageData.setGridTop(grid.yTop);
        comparableImageData.setGridBottom(grid.yBottom);
        //Save letter indications
        if (grid.mapLetterNumToLetterIndication.get(letterInfo.number)!=null) {
            for (LetterIndication letterIndication : grid.mapLetterNumToLetterIndication.get(letterInfo.number)) {
                //If We have secondary grid - need to save them.
                if (letterIndication.getSecondaryGrid()!=null) {
                    Grid secondaryGrid=letterIndication.getSecondaryGrid();
                    //int indent=0; //TODO - this should be change
                    int i=0;
                    for (LetterInfo secondaryLetterInfo : secondaryGrid.letterInfoList) {
                        //The represent letter is not in always true - we should not trust it in letterIndication
                        LetterPlaceResponse letterPlaceResponse=toraDataManager.getLetterPlaceResponse(userProfileHolder.getUserProfile().getNosachType(),currentPage.getPageIndex(),letterInfo.letterIdxInPage+i);
                        //ToraCharacterType toraCharacterType=getCharAtPasuk(letterPlaceResponse.getText(),letterPlaceResponse.getLetterIdxInPasuk());
                        //secondaryLetterInfo.setToraCharacterType(toraCharacterType);
                        //BufferedImage secondaryImgLetter=getImageLetterFromLetterInfo(image, line, secondaryGrid, secondaryLetterInfo, heightOfLetter, maxLetterHeight, averageOfLetterWidth,false);
                        //TODO - check why scaleLDHRT was false in case of secondary letter
                        BufferedImage secondaryImgLetter=getImageLetterFromLetterInfo(image, line, secondaryGrid, secondaryLetterInfo, heightOfLetter, maxLetterHeight, averageOfLetterWidth,true);
                        ComparableImageData secondaryComparableImageData=getComparableImageData(image, secondaryImgLetter, line, secondaryGrid, secondaryLetterInfo, currentPage, heightOfLetter, maxLetterHeight, averageOfLetterWidth);
                        letterIndication.addComparableImageData(secondaryComparableImageData);
                        i++;
                    }
                    //indent+=i;
                }
            }
            comparableImageData.setLetterIndications(grid.mapLetterNumToLetterIndication.get(letterInfo.number));
        }
        return comparableImageData;
    }
    /*private boolean isTagLetter(LetterInfo letterInfo) {
        if (letterInfo.getToraCharacterType()==null) {
            return false;
        }
        if (letterInfo.getToraCharacterType().equals(ToraCharacterType.HE)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.GIMEL)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.NUN)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.SHIN)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.FINAL_NUN)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.BET)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.TZADI)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.FINAL_TZADI)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.HET)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.QOF)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.TET)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.AYIN)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.ZAYIN)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.DALET)) {
            return true;
        } else {
            return false;
        }
    }
    private boolean isLDHRT(LetterInfo letterInfo) {
        if (letterInfo.getToraCharacterType()==null) {
            return false;
        }
        if (letterInfo.getToraCharacterType().equals(ToraCharacterType.LAMED)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.DALET)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.HE)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.RESH)
                || letterInfo.getToraCharacterType().equals(ToraCharacterType.TAV)) {
            return true;
        } else {
            return false;
        }
    }*/

    private void cleanNotRelatedPoints(BufferedImage letterImage, Grid grid, LetterInfo letterInfo,int placeY) {
        int black=Color.BLACK.getRGB();
        int write=Color.WHITE.getRGB();
        for (int px=0;px<letterImage.getWidth();px++) {
            for (int py=0;py<letterImage.getHeight()-placeY;py++) {
                //if image has black but number in grid is not related - clean it
                if ((letterImage.getRGB(px,py+placeY)==black) && grid.data[px+letterInfo.left-grid.xLeft][py+letterInfo.top-grid.yTop]!=letterInfo.number) {
                    letterImage.setRGB(px,py+placeY,write);
                }
            }
        }
    }

    public BufferedImage removeTags(BufferedImage image) {
        int minSizeOfTag=3;
        int maxWidthOfTag=3;
        int tagStart=-1,tagEnd=-1;
        for (int y=0;y<image.getHeight();y++) {
            int[] pixels = new int[image.getWidth()];
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            int blacks=countBlacks(pixels);
            if (blacks<=maxWidthOfTag && blacks>0) {
                if (tagStart==-1) {
                    tagStart=y;
                } else {
                    tagEnd=y;
                }
            } else if (blacks>=maxWidthOfTag) {
                break;
            }
        }
        if (tagEnd-tagStart>=minSizeOfTag) {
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
            image=result;
        }
        return image;
    }

    public void removeTagsFromGrid(Grid grid, LetterInfo letterInfo) {
        int minSizeOfTag=10;
        int maxWidthOfTag=9;
        float ignoreOnTagRelatedPlace=0.2f;
        boolean ignoreTag=false;
        int tagStart=-1,tagEnd=-1;
        for (int y=0;y<letterInfo.ySize;y++) {
            int blacks=0;
            int tagXStart=-1, tagXEnd=-1;
            for (int x=0; x<letterInfo.xSize; x++) {
                if (grid.data[letterInfo.left-grid.xLeft+x][letterInfo.top-grid.yTop+y]==letterInfo.number) {
                    if (tagXStart==-1) {
                        tagXStart=x;
                    }
                    tagXEnd=x;
                    blacks++;
                }
            }
            int centerXOfTag=(tagXEnd-tagXStart)/2+tagXStart;
            float relXPlace=(float)centerXOfTag/letterInfo.xSize;
            if (tagStart==-1 && relXPlace<ignoreOnTagRelatedPlace) {
                ignoreTag=true;
                break;
            }
            if (blacks<=maxWidthOfTag && blacks>0) {
                if (tagStart==-1) {
                    tagStart=y;
                } else {
                    tagEnd=y;
                }
            } else if (blacks>=maxWidthOfTag) {
                break;
            }
        }
        if (!ignoreTag && tagEnd-tagStart>=minSizeOfTag) {
            int hOfTag=tagEnd-tagStart;
            letterInfo.top+=hOfTag;
            letterInfo.ySize-=hOfTag;
        }
    }

    private ToraCharacterType getCharAtPasuk(String pasuk,int idx) {
        int letterIdx=0;
        StringBuilder sb=new StringBuilder();
        for (int i=0;i<pasuk.length();i++) {
            if (pasuk.charAt(i)!=' ') {
                letterIdx++;
            }
            if (idx==letterIdx) {
                return ToraCharacterType.forHebrewName(pasuk.charAt(i));
            }
        }
        return null;
    }
}
