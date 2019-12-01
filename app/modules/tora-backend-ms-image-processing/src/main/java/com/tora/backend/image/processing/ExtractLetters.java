package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.enums.ResponseLetterReasonEnum;
import com.tora.backend.domain.model.image.objects.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 9/29/2019.
 */
@Component
public class ExtractLetters {
    private static final float DEFAULT_COMMON_FACTOR=0.8f;
    private static final float DEFAULT_COMMON_FACTOR_FOR_CUT_LETTER=0.2f;
    private static final float DEFAULT_MIN_DISTANEC_CUT_LETTER=18f;
    private static final float DEFAULT_MIN_AREA_FOR_CUT_LETTER_RELATION=0.07f;
    //private static final int DEFAULT_MIN_AREA_FOR_CUT_LETTER=100;
    //private static final int DEFAULT_MIN_AREA_FOR_DIRTY=90;
    private static final int MIN_SIZE_OF_LETTER_FACTOR=100000;

    private final UserProfileHolder userProfileHolder;
    private final LineSeperator lineSeperator;
    private final SpaceWidthGetter spaceWidthGetter;
    private ThreadLocal<Grid> saveGrid;

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    public ExtractLetters(final UserProfileHolder userProfileHolder,
                          final LineSeperator lineSeperator,
                          final SpaceWidthGetter spaceWidthGetter) {
        this.userProfileHolder=userProfileHolder;
        this.lineSeperator=lineSeperator;
        this.spaceWidthGetter=spaceWidthGetter;
        saveGrid=new ThreadLocal<>();
    }

    public List<Line> extractLettersProcess(BufferedImage image, Page page) {
        int[] lineBorders = lineSeperator.findLinesBorders(image,page.getPageData());
        if (lineBorders==null) {
            return null;
        }
        //Graphics g=image.getGraphics();
        //g.setColor(Color.BLACK);
        //g.drawLine(0, 3819, image.getWidth(), 3819);
        //g.drawLine(0, 3832, image.getWidth(), 3832);
        //g.setColor(Color.WHITE);
        //g.drawLine(0, 3820, image.getWidth(), 3820);
        //g.setColor(Color.BLACK);
        //g.drawLine(0, 3821, image.getWidth(), 3821);
        spaceWidthGetter.process(image,lineBorders, page.getNumOfWords());
        List<Line> lineList=new LinkedList<>();
        List<WordSpace> spaceList=new LinkedList<>();
        int minSpaceBetweenWords=userProfileHolder.getUserProfile().getMinSpaceBetweenWords();

        for (int i=0;i<lineBorders.length-1;i+=2) {
            int lineBorderUp=lineBorders[i];
            int lineBorderDown=lineBorders[i+1];
            if (lineBorderDown==-1 && lineBorderUp==-1) { //Empty line
                continue;
            }
            if (lineBorderDown-lineBorderUp<0) {
                return null;
            }
            boolean inSpace=false ;
            int spaceStart=0;
            int currentSpace=0;
            int HEIGHT_OF_SPACE_CHECK=(int)((float)(lineBorderDown-lineBorderUp+1)*1.1f);
            int[] pixels = new int[HEIGHT_OF_SPACE_CHECK];
            int startY=lineBorderUp+((lineBorderDown-lineBorderUp)-HEIGHT_OF_SPACE_CHECK)/2;
            int startX=image.getWidth()-1;;
            image.getRaster().getPixels(startX, startY,1 , HEIGHT_OF_SPACE_CHECK, pixels);
            while (countBlacks(pixels)==0 && startX>0) {
                startX--;
                try {
                    image.getRaster().getPixels(startX, startY,1 , HEIGHT_OF_SPACE_CHECK, pixels);
                } catch (RuntimeException e) {
                    throw e;
                }
            }
            //Insert the first space of the line
            WordSpace wordSpace=new WordSpace((i/2),0,startX,lineBorderUp,image.getWidth()-startX,(lineBorderDown-lineBorderUp+1));
            spaceList.add(wordSpace);
            //When seperating words we should verify no dirty is coming from neighbour lines. let's ignore 10% from up and 10% from down.
            //int ignoreBlacks=(lineBorderDown-lineBorderUp)/10;
            int ignoreBlacks=0;
            int spaceNumber=0;
            for (int x=startX; x>=0;x--) {
                image.getRaster().getPixels(x, startY,1 , HEIGHT_OF_SPACE_CHECK, pixels);
                if (countBlacks(pixels)<2) {
                    if (inSpace) {
                        currentSpace++;
                    } else {
                        inSpace=true;
                        currentSpace=0;
                    }
                } else { //find blacks
                    if (inSpace) {
                        if (currentSpace>=minSpaceBetweenWords) {
                            spaceNumber++;
                            wordSpace=new WordSpace((i/2),spaceNumber,x+1,lineBorderUp,currentSpace+1,(lineBorderDown-lineBorderUp)+1);
                            spaceList.add(wordSpace);
                        }
                        inSpace=false;
                    }
                }
            }
            wordSpace=new WordSpace((i/2),spaceNumber+1,0,lineBorderUp,currentSpace+1,(lineBorderDown-lineBorderUp)+1);
            spaceList.add(wordSpace);
        }

        List<WordSpace> wordSpacesToRemove=new ArrayList<>();
        WordSpace prev=spaceList.get(0);
        int fixWordNumberInLine=0;
        for (WordSpace wordSpace : spaceList) {
            if (wordSpace.spaceNumberInLine==0) {
                fixWordNumberInLine=0;
            } else {
                wordSpace.spaceNumberInLine-=fixWordNumberInLine;
                if (wordSpace.xLeft+wordSpace.width>=prev.xLeft) {
                    int newWidth=prev.xLeft+prev.width-wordSpace.xLeft;
                    prev.xLeft=wordSpace.xLeft;
                    prev.width=newWidth;
                    wordSpacesToRemove.add(wordSpace);
                    fixWordNumberInLine++;
                    continue;
                }
            }
            prev=wordSpace;
        }
        for (WordSpace wordSpace : wordSpacesToRemove) {
            spaceList.remove(wordSpace);
        }
        int gridLeft,gridTop,gridRight=image.getWidth()-1,gridBottom;
        int countNumOfLettersInPage=0;
        Line prevLine=null;
        Line line=new Line(0,lineBorders[0],lineBorders[1]);
        int extraWrittenOnSpaceSize=userProfileHolder.getUserProfile().getExtraWrittenOnSpaceSize();
        int q=0;
        int lastGridLeft=Integer.MAX_VALUE;
        for (WordSpace wordSpace : spaceList) {
            //System.out.println(wordSpace+", letters so far:"+countNumOfLettersInPage);
            //g.fillRect(wordSpace.xLeft,wordSpace.yTop,wordSpace.width,wordSpace.height);
            if (wordSpace.spaceNumberInLine>0) {
                gridLeft=wordSpace.xLeft+wordSpace.width-1;
                /*if (gridRight-gridLeft<minimumWidthForWord) {
                    return null;
                }*/
                gridTop=wordSpace.yTop-extraWrittenOnSpaceSize;
                if (gridTop<0) {
                    gridTop=0;
                }
                gridBottom=wordSpace.yTop+wordSpace.height-1+extraWrittenOnSpaceSize;
                if (gridBottom>=image.getHeight()) {
                    gridBottom=image.getHeight()-1;
                }
                if (gridLeft>=gridRight) {
                    continue;
                }
                Grid grid=new Grid(gridLeft,gridRight,gridTop,gridBottom);
                grid.wordSpace=wordSpace;
                //create array of LetterRects
                int countLettersInWord=1;
                MaxMinY maxMinY;
                boolean lastLetterWasMerged=false;
                for (LetterRect letterRect : getLetterRects(image, gridLeft,gridTop,gridRight,gridBottom)) {
                    countNumOfLettersInPage++;
                    for (int px=letterRect.right;px>=letterRect.left;px--) {
                        for (int py = wordSpace.yTop; py < wordSpace.yTop+wordSpace.height; py++) {
                            maxMinY=new MaxMinY();
                            if (signAllLinkedPoints(image, grid, new java.awt.Point(px, py), countLettersInWord,maxMinY)) {
                                if (checkSizeOfNewLetter(image,grid,countLettersInWord)) {
                                    if (countLettersInWord > 1 && isSignedMoreThanOneLetter(image, grid, letterRect, countLettersInWord, maxMinY, wordSpace, lastLetterWasMerged)) {
                                        mergeLettersInGrid(grid, countLettersInWord - 1, countLettersInWord);
                                        lastLetterWasMerged = true;
                                    } else {
                                        if (checkPlaceOfNewLetter(image, grid, countLettersInWord, maxMinY)) {
                                            countLettersInWord++;
                                            lastLetterWasMerged = false;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                calculateLettersBordersInGrid(grid);

                mergeLetterIndications(grid);
                if (wordSpace.lineNumber==32 && wordSpace.spaceNumberInLine==1) {
                    logger.info(userProfileHolder.getUserProfile().toString());
                }
                if (line.lineNumber!=wordSpace.lineNumber) {
                    lineList.add(line); //add previous line and create new line
                    prevLine=line;
                    line=new Line(wordSpace.lineNumber,wordSpace.yTop,wordSpace.yTop+wordSpace.height-1);
                }
                checkAttachedLettersBetweenLines(grid,prevLine);
                if (countLettersInWord>1) { //if at least 1 letter (1 letter means countLettersInWord=2)
                    line.addGrid(grid);
                }
                lastGridLeft=grid.xLeft;
                gridRight=Math.min(wordSpace.xLeft,lastGridLeft-1);
            } else {
                gridRight=wordSpace.xLeft;
            }
        }
        lineList.add(line); //add previous line and create new line
        return lineList;
    }


    private List<LetterRect> getLetterRects(BufferedImage image, int left,int top, int right, int bottom) {
        List<LetterRect> letterRectList = new LinkedList<>();


        boolean inLetter=false;
        int[] pixels = new int[bottom-top+1];
        int currentLetter=0;
        for (int x=right; x>=left;x--) {
            try {
                image.getRaster().getPixels(x, top, 1, (bottom - top) + 1, pixels);
            }catch (RuntimeException e) {
                throw e;
            }
            if (countBlacks(pixels)>0) {
                if (inLetter) {
                    currentLetter++;
                } else {
                    inLetter=true;
                    currentLetter=0;
                }
            } else { //find no blacks- it's space
                if (inLetter) {
                    LetterRect letterRect=new LetterRect(x+1,x+currentLetter);
                    letterRectList.add(letterRect);
                    inLetter=false;
                }
            }
        }
        if (inLetter && currentLetter>0) {
            LetterRect letterRect=new LetterRect(left,left+currentLetter);
            letterRectList.add(letterRect);
        }
        return letterRectList;
    }

    private boolean signAllLinkedPoints(BufferedImage image, Grid grid, Point p, int letterNumber, MaxMinY maxMinY) {
        try {
            if (!checkSignedPoint(image, grid, p, letterNumber)) {
                return false;
            } else {
                if (p.y < maxMinY.minY) {
                    maxMinY.minY = p.y;
                }
                if (p.y > maxMinY.maxY) {
                    maxMinY.maxY = p.y;
                }
            }
            /*for (int px=p.x-1;px<=p.x+1;px++) {
                for (int py=p.y-1;py<=p.y+1;py++) {
                    if (px!=p.x || py!=p.y) {
                        Point neibP=new Point(px,py);
                        signAllLinkedPoints(image, grid,neibP,letterNumber, maxMinY);
                    }
                }
            }*/
            Point neibP = new Point(p.x - 1, p.y);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x + 1, p.y);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x, p.y - 1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x, p.y + 1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x - 1, p.y-1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x + 1, p.y-1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x + 1, p.y+1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
            neibP = new Point(p.x - 1, p.y+1);
            signAllLinkedPoints(image, grid, neibP, letterNumber, maxMinY);
        } catch (java.lang.StackOverflowError e) {
            grid.printGrid();
            throw e;
        }

        return true;
    }
    private boolean checkSignedPoint(BufferedImage image, Grid grid, Point p ,int letterNumber) {
        int black=Color.BLACK.getRGB();
        if (p.x<0 || p.y<0 || p.x>=image.getWidth() || p.y>image.getHeight()) {
            return false;
        }
        if (image.getRGB(p.x,p.y)!=black) { //is not black
            return false;
        }
        if (p.y<grid.yTop) {
            //Check that the line is bold like at least 3 pixels
            if ((p.x-1>=0 && image.getRGB(p.x-1,p.y)==black && p.x+1<image.getWidth() && image.getRGB(p.x+1,p.y)==black) ||
                    (p.x-2>=0 && image.getRGB(p.x-1,p.y)==black && image.getRGB(p.x-2,p.y)==black) ||
                    (p.x+2<image.getWidth() && image.getRGB(p.x+1,p.y)==black && image.getRGB(p.x+2,p.y)==black)) {
                grid.yTop = p.y;
                grid.data = resizeArray(grid.data, 0, 0, 1, 0);
            }
        }
        if (p.y>grid.yBottom) {
            //Check that the line is bold like at least 3 pixels
            if ((image.getRGB(p.x-1,p.y)==black && image.getRGB(p.x+1,p.y)==black) ||
                    (p.x-2>=0 && image.getRGB(p.x-1,p.y)==black && image.getRGB(p.x-2,p.y)==black) ||
                    (p.x+2<image.getWidth() && image.getRGB(p.x+1,p.y)==black && image.getRGB(p.x+2,p.y)==black)) {
                grid.yBottom = p.y;
                grid.data = resizeArray(grid.data, 0, 0, 0, 1);
            }
        }
        if (p.x>grid.xRight) {
            //Check that the line is bold like at least 3 pixels
            if ((image.getRGB(p.x,p.y-1)==black && image.getRGB(p.x,p.y+1)==black) ||
                    (image.getRGB(p.x,p.y-1)==black && image.getRGB(p.x,p.y-2)==black) ||
                    (image.getRGB(p.x,p.y+1)==black && image.getRGB(p.x,p.y+2)==black)) {
                grid.xRight=p.x;
                grid.data = resizeArray(grid.data, 0, 1, 0, 0);
            }
        }
        if (p.x<grid.xLeft) {
            //Check that the line is bold like at least 3 pixels
            if ((image.getRGB(p.x,p.y-1)==black && image.getRGB(p.x,p.y+1)==black) ||
                    (image.getRGB(p.x,p.y-1)==black && image.getRGB(p.x,p.y-2)==black) ||
                    (image.getRGB(p.x,p.y+1)==black && image.getRGB(p.x,p.y+2)==black)) {
                grid.xLeft=p.x;
                grid.data = resizeArray(grid.data, 1, 0, 0, 0);
            }
        }
        if (p.x<grid.xLeft || p.x>grid.xRight || p.y<grid.yTop || p.y>grid.yBottom) {
            return false;
        }

        int x=p.x-grid.xLeft;
        int y=p.y-grid.yTop;
        if (grid.data[x][y]==0) {
            grid.data[x][y] = letterNumber;
            return true;
        } else {
            return false;
        }
    }

    private int[][] resizeArray(int[][] data,int left, int right, int top,int bottom) {
        int origH=data[0].length;
        int origW=data.length;
        int newW=origW+left+right;
        int newH=origH+top+bottom;
        int[][] ret=new int[newW][newH];
        for (int x=0;x<origW;x++) {
            for (int y=0;y<origH;y++) {
                ret[x+left][y+top]=data[x][y];
            }
        }
        return ret;
    }

    private boolean isSignedMoreThanOneLetter(BufferedImage image, Grid grid, LetterRect letterRect, int letterNumber, MaxMinY maxMinY, WordSpace wordSpace, boolean lastLetterWasMerged) {
        boolean ret=false;
        if (userProfileHolder.getUserProfile().isDoClassify()) {
            for (int prevLetter = 1; prevLetter < letterNumber; prevLetter++) {
                ret = (ret || isSignedMoreThanOneLetter(image, grid, letterRect, letterNumber, maxMinY, wordSpace, lastLetterWasMerged, prevLetter));
            }
        } else {
            ret = (isSignedMoreThanOneLetter(image, grid, letterRect, letterNumber, maxMinY, wordSpace, lastLetterWasMerged, letterNumber-1));
        }
        return ret;
    }
    private boolean isSignedMoreThanOneLetter(BufferedImage image, Grid grid, LetterRect letterRect, int letterNumber, MaxMinY maxMinY, WordSpace wordSpace, boolean lastLetterWasMerged, int prevLetter) {
        float commonFactor=userProfileHolder.getUserProfile().getCommonFactor();
        if (commonFactor==0) {
            commonFactor=DEFAULT_COMMON_FACTOR;
        }
        //TODO this should be able to maintain in userProfileHolder
        float commonFactorForCutLetter=DEFAULT_COMMON_FACTOR_FOR_CUT_LETTER;
        if (letterNumber==1) {
            return false;
        }
        int countCurrentNumber=0;
        int countPrevNumber=0;
        int countCommonNumber=0;
        int maxYPrev=Integer.MIN_VALUE;
        int minYPrev=Integer.MAX_VALUE;
        int maxXPrev=Integer.MIN_VALUE;
        int minXPrev=Integer.MAX_VALUE;
        int maxX=Integer.MIN_VALUE;
        int minX=Integer.MAX_VALUE;
        Point letterPoint=null;
        for (int px=0; px<=grid.xRight-grid.xLeft;px++) {
            boolean isCurrent=false;
            boolean isPrev=false;
            //for (int py=0; py<=grid.yBottom-grid.yTop;py++) {
            for (int py=grid.wordSpace.yTop-grid.yTop; py<=grid.wordSpace.yTop+grid.wordSpace.height-grid.yTop;py++) {
                if (grid.data[px][py]==letterNumber) {
                    isCurrent=true;
                    if (letterPoint==null) {
                        letterPoint=new Point(px+grid.xLeft,py+grid.yTop);
                    }
                    if (minX>px) {
                        minX=px;
                    }
                    if (maxX<px) {
                        maxX=px;
                    }
                }
                if(grid.data[px][py]==prevLetter) {
                    isPrev=true;
                    if (minYPrev>py) {
                        minYPrev=py;
                    }
                    if (maxYPrev<py) {
                        maxYPrev=py;
                    }
                    if (minXPrev>px) {
                        minXPrev=px;
                    }
                    if (maxXPrev<px) {
                        maxXPrev=px;
                    }
                }
            }
            if (isCurrent && !isPrev) {
                countCurrentNumber++;
            } else if (isPrev && !isCurrent) {
                countPrevNumber++;
            } else if (isPrev && isCurrent) {
                countCommonNumber++;
            }
        }
        if (countCommonNumber==0 && (countPrevNumber==0 || countCurrentNumber==0)) {
            return false;
        }
        maxYPrev+=grid.yTop;
        minYPrev+=grid.yTop;
        maxXPrev+=grid.xLeft;
        minXPrev+=grid.xLeft;
        maxX+=grid.xLeft;
        minX+=grid.xLeft;
        /*Wrong condition!!! if (maxYPrev<=maxMinY.minY || minYPrev>=maxMinY.maxY) {
            return false;
        }*/
        //TODO - another complex check
        /*
            1. Create grid with third height. (double it - up and down)
            2. Copy run the signAllLinkedPoints method on one of the letter pixels.
            3.  Cheeck now gaps and decide.
         */
        int height=grid.yBottom-grid.yTop;
        int width=(grid.xRight-grid.xLeft)*4;
        Grid tripleGird=new Grid(grid.xLeft-width,grid.xRight+width,grid.yTop-height,grid.yBottom+height);
        signAllLinkedPoints(image,tripleGird,letterPoint,letterNumber,maxMinY);
        if (maxMinY.maxY>grid.yBottom && maxMinY.maxY-(grid.yBottom+userProfileHolder.getUserProfile().getSpaceBetweenLines())>grid.yBottom-maxMinY.minY
                || grid.yTop>maxMinY.minY && grid.yTop-maxMinY.minY>grid.yTop-maxMinY.maxY) {
            return false;
        }
        float checkCommonCurrent=countCurrentNumber>0?(float)countCommonNumber/(float)(countCurrentNumber+countCommonNumber):1;
        float checkCommonPrev=countPrevNumber>0?(float)countCommonNumber/(float)(countPrevNumber+countCommonNumber):1;
        int subLetterH=maxMinY.maxY-maxMinY.minY;
        if (!userProfileHolder.getUserProfile().isDoClassify()) {
            if   ((checkCommonCurrent>=commonFactor || checkCommonPrev>=commonFactor) &&
                (maxMinY.minY < minYPrev+(float)(maxYPrev-minYPrev)*0.8f) &&
                (maxMinY.maxY > minYPrev+(float)(maxYPrev-minYPrev)*0.85f) &&
                (maxMinY.minY>wordSpace.yTop+wordSpace.height*0.24) &&
                (maxMinY.maxY<wordSpace.yTop+wordSpace.height*1.5f+userProfileHolder.getUserProfile().getSpaceBetweenLines())) {
                //Save the prev letter for He-Kuf Classification
                int letterIndicationNum=prevLetter;
                Grid secondaryGrid=grid.clone();
                int[] letters=new int[]{letterIndicationNum};
                resetGridForSpecificLetters(secondaryGrid, letters,true);
                calculateLettersBordersInGrid(secondaryGrid);
                LetterIndication letterIndication = new LetterIndication(ResponseLetterReasonEnum.TRAIN_HE_QUF_LETTER1,
                        Math.min(minXPrev, minX),
                        Math.max(maxXPrev, maxX),
                        Math.min(minYPrev, maxMinY.minY),
                        Math.max(minYPrev, maxMinY.maxY),
                        letters);
                letterIndication.setCommonPercent(Math.max(checkCommonCurrent,checkCommonPrev));
                letterIndication.setSecondaryGrid(secondaryGrid);
                addLetterIndication(grid, letterIndicationNum, letterIndication);

                letterIndicationNum=letterNumber;
                secondaryGrid=grid.clone();
                letters=new int[]{letterIndicationNum};
                resetGridForSpecificLetters(secondaryGrid, letters,true);
                calculateLettersBordersInGrid(secondaryGrid);
                letterIndication = new LetterIndication(ResponseLetterReasonEnum.TRAIN_HE_QUF_LETTER2,
                        Math.min(minXPrev, minX),
                        Math.max(maxXPrev, maxX),
                        Math.min(minYPrev, maxMinY.minY),
                        Math.max(minYPrev, maxMinY.maxY),
                        new int[]{letterIndicationNum-1});
                letterIndication.setCommonPercent(Math.max(checkCommonCurrent,checkCommonPrev));
                letterIndication.setSecondaryGrid(secondaryGrid);
                addLetterIndication(grid, letterIndicationNum-1, letterIndication);
                return true;
            } else {
                if ((checkCommonCurrent>=0.66667f || checkCommonPrev>=0.66667f) && !checkOutOfLine(maxMinY.minY,maxMinY.maxY,grid) && !checkOutOfLine(minYPrev, maxYPrev, grid)) {
                    return true;
                }
                return false;
            }
        }
        //int heightOf2Letters=Math.max(maxYPrev,maxMinY.maxY)-Math.min(maxMinY.minY,minYPrev);
        int minDistanceBetweenLetters=getMinDistanceBetweenLetters(grid,prevLetter,letterNumber);
        int minSizeOfLetter=userProfileHolder.getUserProfile().getDirtySize();
        if ((checkCommonCurrent>0 || checkCommonPrev>0) //it's not clear what's the idea of this condition but it's totally wrong! || minDistanceBetweenLetters<minSizeOfLetter)
            && !checkOutOfLine(maxMinY.minY,maxMinY.maxY,grid)
            && !checkOutOfLine(minYPrev, maxYPrev, grid))
        {
            int areaPrevLetter=(countLetterPointsGrid(grid,prevLetter));
            int areaLetter=countLetterPointsGrid(grid,letterNumber);
            float relationAreas=areaPrevLetter>areaLetter?(float)areaLetter/areaPrevLetter:(float)areaPrevLetter/areaLetter;
            if (relationAreas<DEFAULT_MIN_AREA_FOR_CUT_LETTER_RELATION && areaLetter<minSizeOfLetter) {
                for (int px=0;px<grid.xRight-grid.xLeft+1;px++) {
                    for (int py=0;py<grid.yBottom-grid.yTop+1;py++) {
                        if (grid.data[px][py]==letterNumber) {
                            grid.data[px][py]=-1;
                        }
                    }
                }
                //The new letter was removed as a dirty.
                //TODO - this dirty should be thrown to the user as a dirty!
                return true;
            }
            ResponseLetterReasonEnum responseLetterReasonEnum;
            if (checkCommonCurrent>0 || checkCommonPrev>0) {
                responseLetterReasonEnum=ResponseLetterReasonEnum.LETTER_COVER_LETTER;
            } else {
                responseLetterReasonEnum=ResponseLetterReasonEnum.CUT_LETTER;
            }

            int[] letters=new int[]{prevLetter, letterNumber};
            LetterIndication letterIndication = new LetterIndication(responseLetterReasonEnum,
                    Math.min(minXPrev, minX),
                    Math.max(maxXPrev, maxX),
                    Math.min(minYPrev, maxMinY.minY),
                    Math.max(minYPrev, maxMinY.maxY),
                    letters);

            letterIndication.setMinDistanceOfLetters(minDistanceBetweenLetters);
            letterIndication.setCommonPercent(Math.max(checkCommonCurrent,checkCommonPrev));
            //Merge 2 letters x|y to xy
            int letterIndicationNum=prevLetter;
            Grid secondaryGrid=grid.clone();
            resetGridForSpecificLetters(secondaryGrid, letters,true);
            mergeLettersInGrid(secondaryGrid,1,letterNumber-prevLetter+1);
            calculateLettersBordersInGrid(secondaryGrid);
            letterIndication.setSecondaryGrid(secondaryGrid);
            addLetterIndication(grid, letterIndicationNum, letterIndication);
            return false;
        }
        /*int heightOfPrevLetter=maxYPrev-minYPrev;
        int widthOfPrevLetter=maxXPrev-minXPrev;
        int widthOfCurrentLetter=maxX-minX;
        if ((maxMinY.minY > minYPrev+(float)heightOfPrevLetter*0.3f) &&
                (maxMinY.minY < minYPrev+(float)heightOfPrevLetter*0.89f) &&
                (maxMinY.maxY > minYPrev+(float)heightOfPrevLetter*0.9f) &&
                (maxMinY.minY>wordSpace.yTop+wordSpace.height*0.24) &&
                (maxMinY.maxY < minYPrev+(float)heightOfPrevLetter*1.7f) &&
                widthOfCurrentLetter < widthOfPrevLetter*0.6f &&
                (checkCommonCurrent > 0.1 || checkCommonPrev > 0.1)) {
            return true;
        }*/
        return false;
    }


    private void mergeLettersInGrid(Grid grid,int startNumber, int endNumber) {
        saveGrid.set(grid.clone());
        for (int px=0;px<=grid.xRight-grid.xLeft;px++) {
            for (int py=0;py<=grid.yBottom-grid.yTop;py++) {
                if (grid.data[px][py]>=startNumber && grid.data[px][py]<=endNumber) {
                    grid.data[px][py]=startNumber;
                }
            }
        }
    }

    private boolean checkPlaceOfNewLetter(BufferedImage image, Grid grid,int countLettersInWord, MaxMinY maxMinY) {
        Point letterPoint=null;
        if (checkOutOfLine(maxMinY.minY,maxMinY.maxY,grid)) {
            //System.out.println("Removing a letter? that not in place!!!");
            //System.out.println("Before:");
            //grid.printGrid();
            for (int px=0;px<grid.xRight-grid.xLeft+1;px++) {
                for (int py=0;py<grid.yBottom-grid.yTop+1;py++) {
                    if (grid.data[px][py]==countLettersInWord) {
                        grid.data[px][py]=-1;
                    }
                }
            }
            //System.out.println("After:");
            //grid.printGrid();
            return false;
        }
        for (int px=0;px<grid.xRight-grid.xLeft+1;px++) {
            for (int py = 0; py < grid.yBottom - grid.yTop + 1; py++) {
                if (grid.data[px][py]==countLettersInWord) {
                    if (letterPoint==null) {
                        letterPoint = new Point(px+grid.xLeft,py+grid.yTop);
                    } else {
                        break;
                    }

                }
            }
        }
        int height=grid.yBottom-grid.yTop;
        int width=(grid.xRight-grid.xLeft)*4;
        int newGridLeft=grid.xLeft-width>0?grid.xLeft-width:0;
        int newGridRight=grid.xRight+width<image.getWidth()?grid.xRight+width:image.getWidth();
        Grid tripleGird=new Grid(newGridLeft,newGridRight,grid.yTop-height,grid.yBottom+height);
        signAllLinkedPoints(image,tripleGird,letterPoint,countLettersInWord,maxMinY);
        if ((maxMinY.maxY>grid.yBottom && maxMinY.maxY-grid.yBottom>grid.yBottom-maxMinY.minY)||
                (maxMinY.minY<grid.yTop && grid.yTop-maxMinY.minY>maxMinY.maxY-grid.yTop)) {
            for (int px=0;px<grid.xRight-grid.xLeft+1;px++) {
                for (int py=0;py<grid.yBottom-grid.yTop+1;py++) {
                    if (grid.data[px][py]==countLettersInWord) {
                        grid.data[px][py]=-1;
                    }
                }
            }
            return false;
        }
        return true;
    }

    private void calculateLettersBordersInGrid(Grid grid) {
        grid.letterInfoList=new ArrayList();
        int letter=1;
        boolean letterFound;
        int maxY=Integer.MIN_VALUE;
        int minY=Integer.MAX_VALUE;
        int minXWithLetter=Integer.MAX_VALUE;
        int maxXWithLetter=Integer.MIN_VALUE;
        while (true) {
            letterFound=false;
            int maxTopOfLetter=Integer.MAX_VALUE;
            int maxBottomOfLetter=Integer.MIN_VALUE;
            int rightIndexOfLetter=Integer.MIN_VALUE;
            int leftIndexOfLetter=Integer.MAX_VALUE;
            for (int px=grid.xRight;px>=grid.xLeft;px--) {
                for (int py=grid.yTop; py<=grid.yBottom;py++) {
                    if (grid.data[px-grid.xLeft][py-grid.yTop]==letter) {
                        if (grid.mapLetterToFirstPoint.get(letter)==null) {
                            grid.mapLetterToFirstPoint.put(letter,new com.tora.backend.domain.model.Point(px,py));
                        }
                        if (minXWithLetter>px-grid.xLeft) {
                            minXWithLetter=px-grid.xLeft;
                        }
                        if (maxXWithLetter<px-grid.xLeft) {
                            maxXWithLetter=px-grid.xLeft;
                        }
                        if (minY>py-grid.yTop) {
                            minY=py-grid.yTop;
                        }
                        if (maxY<py-grid.yTop) {
                            maxY=py-grid.yTop;
                        }
                        if (maxTopOfLetter>py) {
                            maxTopOfLetter=py;
                        }
                        if (maxBottomOfLetter<py) {
                            maxBottomOfLetter=py;
                        }
                        if (rightIndexOfLetter==Integer.MIN_VALUE) {
                            rightIndexOfLetter=px;
                        }
                        leftIndexOfLetter=px;
                        letterFound=true;
                    }
                }
            }
            if (letterFound) {
                LetterInfo letterInfo=new LetterInfo(letter,rightIndexOfLetter,leftIndexOfLetter,maxTopOfLetter,maxBottomOfLetter);
                grid.letterInfoList.add(letterInfo);
            } else {
                break;
            }
            letter++;
        }
        if (letter==1) { //no letter was found
            maxXWithLetter=grid.xRight-grid.xLeft;
            minXWithLetter=0;
        }
        //int origW=grid.data.length;
        int[][] newData=new int[maxXWithLetter-minXWithLetter+1][maxY-minY+1];
        for (int x=minXWithLetter;x<=maxXWithLetter;x++) {
            for (int y=minY;y<=maxY;y++) {
                newData[x-minXWithLetter][y-minY]=grid.data[x][y];
            }
        }
        grid.data=newData;
        int newHeight=maxY-minY;
        int newWidth=maxXWithLetter-minXWithLetter;
        grid.yTop=grid.yTop+minY;
        grid.yBottom=grid.yTop+newHeight;
        grid.xLeft=grid.xLeft+minXWithLetter;
        grid.xRight=grid.xLeft+newWidth;
    }

    private boolean checkSizeOfNewLetter(BufferedImage image, Grid grid,int countLettersInWord) {
        int sumOfPixels=countLetterPointsGrid(grid,countLettersInWord);
        //int minSizeOfLetter=image.getWidth() * image.getHeight() / MIN_SIZE_OF_LETTER_FACTOR;
        //TODO - in case of "dirty" this should be kept on grid as a dirty map, with grid for dirty only.
        //TODO - then on imageProcessing, populate the LetterDirty Map with dirty image.

        /*if (grid.mapLetterNumToLetterIndication.get(countLettersInWord-1)!=null) {
            for (LetterIndication letterIndication : grid.mapLetterNumToLetterIndication.get(countLettersInWord - 1)) {
                if (letterIndication.getReasonEnum().equals(ResponseLetterReasonEnum.LETTER_COVER_LETTER) || letterIndication.getReasonEnum().equals(ResponseLetterReasonEnum.CUT_LETTER)) {
                    return true;
                }
            }
        }*/
        int minSizeOfLetter=userProfileHolder.getUserProfile().getDirtySize();

        if (sumOfPixels<minSizeOfLetter) {
            //System.out.println("Removing a letter? with "+sumOfPixels+" Pixels!!!");
            //System.out.println("Before:");
            //grid.printGrid();
            for (int px=0;px<grid.xRight-grid.xLeft+1;px++) {
                for (int py=0;py<grid.yBottom-grid.yTop+1;py++) {
                    if (grid.data[px][py]==countLettersInWord) {
                        grid.data[px][py]=-1;
                    }
                }
            }
            //System.out.println("After:");
            //grid.printGrid();
            return false;
        }
        return true;
    }

    private float getCommonInLineFactor(int letterH1,int letterH2, int lineH1, int lineH2) {
        float commonInLine=0;

        return commonInLine;
    }

    private int getMinDistanceBetweenLetters(Grid grid,int letter1, int letter2) {
        int gridWidth=grid.xRight-grid.xLeft+1;
        int gridHeight=grid.yBottom-grid.yTop+1;
        //Step 1 - optimize array
        Grid newGrid=new Grid(grid.xLeft,grid.xRight,grid.yTop,grid.yBottom);
        for (int x=0;x<gridWidth;x++) {
            for (int y=0;y<gridHeight;y++) {
                if (grid.data[x][y]==letter1 || grid.data[x][y]==letter2) {
                    int countEmptyNeighbour=0;
                    for (int i=-1;i<2;i++) {
                        for (int j=-1;j<2;j++) {
                            if (x+i>0 && x+i<gridWidth && y+j>0 && y+j<gridHeight && grid.data[x+i][y+j]==0) {
                                countEmptyNeighbour++;
                            }
                        }
                    }
                    if (countEmptyNeighbour>=3) {
                        newGrid.data[x][y]=grid.data[x][y];
                    }
                }
            }
        }
        //Step 2 - build arrays of lists

        List<Integer>[] mapXToYListLetter1=new ArrayList[gridWidth];
        List<Integer>[] mapXToYListLetter2=new ArrayList[gridWidth];
        for (int x=0;x<gridWidth;x++) {
            List<Integer> listOfY1=new ArrayList<>();
            List<Integer> listOfY2=new ArrayList<>();
            for (int y=0;y<gridHeight;y++) {
                if (newGrid.data[x][y]==letter1) {
                    listOfY1.add(y);
                } else if (newGrid.data[x][y]==letter2) {
                    listOfY2.add(y);
                }
            }
            if (listOfY1.size()>0) {
                mapXToYListLetter1[x]=listOfY1;
            }
            if (listOfY2.size()>0) {
                mapXToYListLetter2[x]=listOfY2;
            }
        }
        //Step 3 - find min distance;
        double minDistance=Double.MAX_VALUE;
        for (int x1=0;x1<gridWidth;x1++) {
            if (mapXToYListLetter1[x1]!=null) {
                List<Integer> listOfY1=mapXToYListLetter1[x1];
                for (Integer y1 : listOfY1) {
                    //for each x1,y1 check a distance to each x,y of letter2
                    for (int x2=0;x2<gridWidth;x2++) {
                        if (mapXToYListLetter2[x2]!=null) {
                            List<Integer> listOfY2=mapXToYListLetter2[x2];
                            for (Integer y2 : listOfY2) {
                                double distance=Math.pow((x2-x1),2)+Math.pow((y2-y1),2);
                                if (minDistance>distance) {
                                    minDistance=distance;
                                }
                            }
                        }
                    }
                }
            }
        }
        return (int)minDistance;
        //return (minDistance<=DEFAULT_MIN_DISTANEC_CUT_LETTER);
    }

    private void addLetterIndication(Grid grid, int letterNum, LetterIndication letterIndication) {
        List<LetterIndication> letterIndications;
        if (grid.mapLetterNumToLetterIndication.containsKey(letterNum)) {
            letterIndications=grid.mapLetterNumToLetterIndication.get(letterNum);
        } else {
            letterIndications=new ArrayList<>();
            grid.mapLetterNumToLetterIndication.put(letterNum,letterIndications);
        }
        boolean foundThatIndication=false;
        /*for (LetterIndication letterIndication1 : letterIndications) {
            if (letterIndication1.getReasonEnum().equals(letterIndication.getReasonEnum())) {
                foundThatIndication=true;
            }
        }*/
        if (!foundThatIndication) {
            letterIndications.add(letterIndication);
        }
    }

    private void resetGridForSpecificLetters(Grid grid, int[] letterNumbers, boolean resetToOne) {
        Map<Integer,Integer> lettersMap=new HashMap();
        int max=Integer.MIN_VALUE;
        int min=Integer.MAX_VALUE;
        for (int letterNumber : letterNumbers) {
            if (max<letterNumber) {
                max=letterNumber;
            }
            if (min>letterNumber) {
                min=letterNumber;
            }

        }
        int num=1;
        for (int letterNumber=min;letterNumber<=max;letterNumber++) {
            lettersMap.put(letterNumber,num++);
        }


        for (int px = 0; px < grid.xRight - grid.xLeft + 1; px++) {
            for (int py = 0; py < grid.yBottom - grid.yTop + 1; py++) {
                if (lettersMap.containsKey(grid.data[px][py])) {
                    if (resetToOne) {
                        grid.data[px][py] = lettersMap.get(grid.data[px][py]);
                    }
                } else {
                    grid.data[px][py]=0;
                }
            }
        }
    }

    private void combine2Grids(Grid source, Grid target) {
        for (int px = 0; px < target.xRight - target.xLeft + 1; px++) {
            for (int py = 0; py < target.yBottom - target.yTop + 1; py++) {
                target.data[px][py] = Math.max(target.data[px][py],source.data[px][py]);
            }
        }
    }

    private void copyGrid(Grid source, Grid target) {
        for (int px = 0; px < target.xRight - target.xLeft + 1; px++) {
            for (int py = 0; py < target.yBottom - target.yTop + 1; py++) {
                target.data[px][py] = source.data[px][py];
            }
        }
    }

    //Check all grids from prev line if there is a common points
    //If found common:
    //1. find the middle - letter where the num of points on X is minimal
    //2. in lower line grid - all points above the middle - change to -1, calculate again the grid.
    //3. in the upper line grid - all points below the middle - change to -1 calculate again the grid.
    //4. for each letter - add letterIndication with showOnlyOnFailed=false with no a message only about "אותיות דבוקות"
    private void checkAttachedLettersBetweenLines(Grid currentGrid, Line prevLine) {
        if (prevLine==null) {
            return;
        }
        for (Integer letterNum : currentGrid.mapLetterToFirstPoint.keySet()) {
            com.tora.backend.domain.model.Point currentPoint=currentGrid.mapLetterToFirstPoint.get(letterNum);
            for (Grid prevGrid : prevLine.gridList) {
                for (Integer prevLetterNum : prevGrid.mapLetterToFirstPoint.keySet()) {
                    com.tora.backend.domain.model.Point prevPoint = prevGrid.mapLetterToFirstPoint.get(prevLetterNum);
                    int imageX=prevPoint.getX();
                    int imageY=prevPoint.getY();
                    if (    imageX >= currentGrid.xLeft &&
                            imageX <= currentGrid.xRight &&
                            imageY >= currentGrid.yTop &&
                            imageY <= currentGrid.yBottom &&
                            currentGrid.data[imageX-currentGrid.xLeft][imageY-currentGrid.yTop] == letterNum) { //Found common letters
                        //find letterInfo
                        LetterInfo currentLetterInfo = null;
                        for (LetterInfo letterInfo : currentGrid.letterInfoList) {
                            if (letterInfo.number == letterNum) {
                                currentLetterInfo = letterInfo;
                                break;
                            }
                        }
                        //guess the middle (absolute image value)
                        if (currentLetterInfo == null) {
                            throw new RuntimeException("checkAttachedLettersBetweenLines: Can't find the requested letterInfo: " + letterNum);
                        }
                        int middle = currentLetterInfo.top + (currentLetterInfo.bottom - currentLetterInfo.top) / 2;
                        int _y = middle;
                        int dir = 1;
                        int minSumOfX = sumPointsInX(currentGrid, _y, letterNum);
                        //Trying to get better on below middle
                        int optimumY = middle;
                        while (true) {
                            _y += 1;
                            int s = sumPointsInX(currentGrid, _y, letterNum);
                            if (s < minSumOfX) {
                                minSumOfX = s;
                                optimumY = _y;
                            } else {
                                break;
                            }
                        }
                        _y = middle;
                        while (true) {
                            _y -= 1;
                            int s = sumPointsInX(currentGrid, _y, letterNum);
                            if (s < minSumOfX) {
                                minSumOfX = s;
                                optimumY = _y;
                            } else {
                                break;
                            }
                        }
                        //Now in current grid letter - rest all upper points
                        //Private Tuning for LAMED
                        int correctionForLamed=userProfileHolder.getUserProfile().getMaxOfLetterHeight()/5;
                        for (int x=currentGrid.xLeft;x<=currentGrid.xRight;x++) {
                            for (int y=currentGrid.yTop;y<optimumY-correctionForLamed;y++) {
                                if (currentGrid.data[x-currentGrid.xLeft][y-currentGrid.yTop]==letterNum) {
                                    currentGrid.data[x - currentGrid.xLeft][y - currentGrid.yTop] = -1;
                                }
                            }
                        }
                        calculateLettersBordersInGrid(currentGrid);
                        currentLetterInfo = null;
                        for (LetterInfo letterInfo : currentGrid.letterInfoList) {
                            if (letterInfo.number == letterNum) {
                                currentLetterInfo = letterInfo;
                                break;
                            }
                        }
                        LetterIndication letterIndication = new LetterIndication(ResponseLetterReasonEnum.UP_ATTACHED_LETTERS,
                                currentLetterInfo.left,
                                currentLetterInfo.left+currentLetterInfo.xSize,
                                currentLetterInfo.top,
                                currentLetterInfo.top+currentLetterInfo.ySize,
                                new int[]{letterNum});
                        //letterIndication.setShowOnlyOnFailedLetter(false);
                        //TODO - need to fix the old letter indications.
                        /*
                        if letter indication with CUT or COMMON letter exists -
                            compare data on related letterNum - all places with -1 on current grid should be -1 also on letterIndication secondary grid.
                            if letters are no longer common
                         */
                        addLetterIndication(currentGrid,letterNum,letterIndication);

                        //Now in prev grid letter - rest all down middle points
                        for (int x=prevGrid.xLeft;x<=prevGrid.xRight;x++) {
                            for (int y=optimumY+1;y<=prevGrid.yBottom;y++) {
                                if (prevGrid.data[x-prevGrid.xLeft][y-prevGrid.yTop]==prevLetterNum) {
                                    prevGrid.data[x - prevGrid.xLeft][y - prevGrid.yTop] = -1;
                                }
                            }
                        }
                        calculateLettersBordersInGrid(prevGrid);

                        if (prevGrid.mapLetterNumToLetterIndication!=null) {
                            if (prevGrid.mapLetterNumToLetterIndication.get(prevLetterNum)!=null) {
                                for (LetterIndication prevLetterIndication : prevGrid.mapLetterNumToLetterIndication.get(prevLetterNum)) {
                                    Grid secondaryGrid=prevLetterIndication.getSecondaryGrid();
                                    for (int x=secondaryGrid.xLeft;x<=secondaryGrid.xRight;x++) {
                                        for (int y=optimumY+1;y<=secondaryGrid.yBottom;y++) {
                                            if (secondaryGrid.data[x-secondaryGrid.xLeft][y-secondaryGrid.yTop]==1) {
                                                secondaryGrid.data[x - secondaryGrid.xLeft][y - secondaryGrid.yTop] = -1;
                                            }
                                        }
                                    }
                                    calculateLettersBordersInGrid(secondaryGrid);
                                }
                            }
                        }

                        LetterInfo prevLetterInfo = null;
                        for (LetterInfo letterInfo : prevGrid.letterInfoList) {
                            if (letterInfo.number == prevLetterNum) {
                                prevLetterInfo = letterInfo;
                                break;
                            }
                        }
                        letterIndication = new LetterIndication(ResponseLetterReasonEnum.DOWN_ATTACHED_LETTERS,
                                prevLetterInfo.left,
                                prevLetterInfo.left+prevLetterInfo.xSize,
                                prevLetterInfo.top,
                                prevLetterInfo.top+prevLetterInfo.ySize,
                                new int[]{prevLetterNum});
                        //letterIndication.setShowOnlyOnFailedLetter(false);
                        addLetterIndication(prevGrid,prevLetterNum,letterIndication);
                    }
                }
            }
        }
    }

    private int sumPointsInX(Grid grid,int y, int letterNum) {
        int sumOfXPoints=0;
        for (int x=grid.xLeft;x<=grid.xRight;x++) {
            if (grid.data[x-grid.xLeft][y-grid.yTop]==letterNum) {
                sumOfXPoints++;
            }
        }
        return sumOfXPoints;
    }

    private void mergeLetterIndications(Grid grid) {
        LetterIndication currentLetterIndication;
        Map<Integer,List<LetterIndication>> newMapLetterNumToLetterIndication=new HashMap<>();
        for (int letter1 : grid.mapLetterNumToLetterIndication.keySet()) {
            List <LetterIndication> newLetterIndicationList=new ArrayList<>();
            List <LetterIndication> letterIndicationList1=grid.mapLetterNumToLetterIndication.get(letter1);
            for (LetterIndication letterIndication1 : letterIndicationList1) {
                currentLetterIndication=letterIndication1;
                newLetterIndicationList.add(currentLetterIndication);
                if (letterIndication1.getLetters().length<2) {
                    continue;
                }
                for (int letter2 : grid.mapLetterNumToLetterIndication.keySet()) {
                    if (letter1==letter2) {
                        continue;
                    }
                    List <LetterIndication> letterIndicationList2=grid.mapLetterNumToLetterIndication.get(letter2);
                    for (LetterIndication letterIndication2 : letterIndicationList2) {
                        if (letterIndication2.getLetters().length<2) {
                            continue;
                        }
                        if (currentLetterIndication.getLetters()[currentLetterIndication.getLetters().length-1]
                                ==
                                letterIndication2.getLetters()[0]) {
                            currentLetterIndication = mergeLetterIndications(currentLetterIndication,letterIndication2);
                            newLetterIndicationList.add(currentLetterIndication);
                        }
                    }
                }
            }
            newMapLetterNumToLetterIndication.put(letter1,newLetterIndicationList);
        }
        grid.mapLetterNumToLetterIndication=newMapLetterNumToLetterIndication;
    }

    private LetterIndication mergeLetterIndications(LetterIndication letterIndication1, LetterIndication letterIndication2) {

        LetterIndication target=new LetterIndication(letterIndication1.getReasonEnum(),
                Math.min(letterIndication1.getStartX(),letterIndication2.getStartX()),
                Math.max(letterIndication1.getEndX(),letterIndication2.getEndX()),
                Math.min(letterIndication1.getStartY(),letterIndication2.getStartY()),
                Math.max(letterIndication1.getEndY(),letterIndication2.getEndY()),
                mergeLetters(letterIndication1.getLetters(),letterIndication2.getLetters())
        );
        target.setCommonPercent(Math.min(letterIndication1.getCommonPercent(),letterIndication2.getCommonPercent()));
        target.setHideByDefault(letterIndication1.isHideByDefault());
        target.setSecondaryGrid(merge2Grids(letterIndication1.getSecondaryGrid(),letterIndication2.getSecondaryGrid()));
        return target;
    }

    private Grid merge2Grids(Grid grid1, Grid grid2) {
        Grid targetGrid=new Grid(
                Math.min(grid1.xLeft,grid2.xLeft),
                Math.max(grid1.xRight, grid2.xRight),
                Math.min(grid1.yTop,grid2.yTop),
                Math.max(grid1.yBottom,grid2.yBottom));

        for (int px=0; px<=targetGrid.xRight-targetGrid.xLeft;px++) {
            for (int py = 0; py <= targetGrid.yBottom - targetGrid.yTop; py++) {
                int px1=px+targetGrid.xLeft-grid1.xLeft;
                int px2=px+targetGrid.xLeft-grid2.xLeft;
                int py1=py+targetGrid.yTop-grid1.yTop;
                int py2=py+targetGrid.yTop-grid2.yTop;
                if (px1>-1 && py1>-1 && px1<grid1.data.length && py1<grid1.data[0].length && grid1.data[px1][py1] == 1) {
                    targetGrid.data[px][py] = 1;
                }
                if (px2>-1 && py2>-1 && px2<grid2.data.length && py2<grid2.data[0].length && grid2.data[px2][py2] == 1) {
                    targetGrid.data[px][py] = 1;
                }
            }
        }
        calculateLettersBordersInGrid(targetGrid);
        return targetGrid;
    }

    private int[] mergeLetters(int[] list1, int[] list2) {
        Set<Integer> set=new LinkedHashSet<>();
        for (int x : list1) {
            set.add(x);
        }
        for (int x : list2) {
            set.add(x);
        }
        int[] n = new int[set.size()];
        int i=0;
        for (int x : set) {
            n[i++]=x;
        }
        return n;
    }

    private boolean checkOutOfLine(int minY, int maxY, Grid grid) {
        return (((minY>=grid.wordSpace.yTop+grid.wordSpace.height*0.45f) && ((maxY-minY)>(grid.wordSpace.yTop+grid.wordSpace.height+userProfileHolder.getUserProfile().getExtraWrittenOnSpaceSize()-minY)*1.58))
                ||
                ((maxY<=grid.wordSpace.yTop+grid.wordSpace.height*0.47) /* Don't reduce this value*/&& (maxY-grid.wordSpace.yTop)<(grid.wordSpace.yTop-minY))); //dont decrease 2.2
    }


    private int countLetterPointsGrid(Grid grid,int letterNum) {
        int sum=0;
        for (int px = 0; px <= grid.xRight - grid.xLeft; px++) {
            for (int py = 0; py <= grid.yBottom - grid.yTop; py++) {
                if (grid.data[px][py]==letterNum) {
                    sum++;
                }
            }
        }
        return sum;
    }
}
