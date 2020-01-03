package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.PageData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 9/28/2019.
 */
@Component
public class LineSeperator {
    private static final float GOOD_JUMP_OF_BLACKS_FACTOR=20f;
    private static final int JUMP_CHECK_HEIGHT_FACTOR=400;
    private static final int IGNOR_END_PAGE_HEIGHT=4;
    private static final int CHECK_MINIMUM_ARROUND_CENTER_FACTOR=4;
    private static final int BULK_OF_BLACKS=20;
    private static final int START_OF_FIRST_LINE_FACTOR=35;
    private static final int START_OF_LAST_LINE_FACTOR=35;
    //private static final int START_OF_LINE_FACTOR=10;
    private static final int IGNORE_PIXELS_FROM_START=20;
    private static final int IGNORE_PIXELS_FROM_END=60;
    private final UserProfileHolder userProfileHolder;
    private final RotateProcessing rotateProcessing;

    @Autowired
    public LineSeperator(final UserProfileHolder userProfileHolder, final RotateProcessing rotateProcessing) {
        this.userProfileHolder=userProfileHolder;
        this.rotateProcessing=rotateProcessing;
    }

    public int[] findLinesBorders(BufferedImage image, PageData pageData) {
        int NUM_OF_LINES=pageData.getNumOfLines();
        //image.setData(rotateProcessing.splitRotateAndMergeImage(image,1, 60, NUM_OF_LINES).getData());
        int [] lineBorders= new int[NUM_OF_LINES*2];
        int sumOfBlacks[]=new int[image.getHeight()];
        //Step 1 - sumOfBlacks Per line
        for (int y=0;y<image.getHeight();y++) {
            int[] pixels = new int[image.getWidth()];
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            sumOfBlacks[y]=countBlacks(pixels);
            /*if (y<100) {
                System.out.println("sumOfBlacks:("+y+"): "+sumOfBlacks[y]);
            } else {
                //System.out.println(0);
            }*/
        }
        //Step 2 - find start of all
        int y=image.getHeight()/100;//IGNORE_PIXELS_FROM_START;
        int ignoreBlacksThreshold=image.getWidth()/START_OF_FIRST_LINE_FACTOR;
        while (sumOfBlacks[y]<ignoreBlacksThreshold) {
            y++;
        }
        int startY=y;
        //System.out.println("Start Of Page:"+startY);
        //Step 3 - find end of all
        ignoreBlacksThreshold=image.getWidth()/START_OF_LAST_LINE_FACTOR;
        y=image.getHeight()-1-image.getHeight()/100;//IGNORE_PIXELS_FROM_END;
        while (sumOfBlacks[y]<ignoreBlacksThreshold) {
            y--;
        }
        int endY=y;
        //System.out.println("End Of Page:"+endY);
        //Step 4 - find estimate height of line
        float heightOfLine=(float)(endY-startY)/NUM_OF_LINES;
        //System.out.println(heightOfLine);
        //Step 5 - fine tune border of each line - by local minimum
        float[] centerOfLines = new float[NUM_OF_LINES+1];
        centerOfLines[0]=startY;
        centerOfLines[NUM_OF_LINES]=endY;
        for (int i=1;i<NUM_OF_LINES;i++) {
            centerOfLines[i]=centerOfLines[i-1]+heightOfLine;
        }
        int checkMinArroundCenter=(int)(heightOfLine/CHECK_MINIMUM_ARROUND_CENTER_FACTOR);
        for (int i=1;i<NUM_OF_LINES;i++) {
            int min=Integer.MAX_VALUE;
            int minY=(int)centerOfLines[i];
            centerOfLines[i]=getLocalMin(sumOfBlacks,(int)centerOfLines[i]-checkMinArroundCenter,(int)centerOfLines[i]+checkMinArroundCenter);
        }
        //Step 6 - find first max after half and max before half
        for (int i=0;i<NUM_OF_LINES;i++) {
            y=(int)centerOfLines[i];
            int maxYOfLine=getLocalMax(sumOfBlacks,y,y+(int)(heightOfLine/1.5f));
            int minYBetween2Max=getLocalMin(sumOfBlacks,maxYOfLine,maxYOfLine+(int)(heightOfLine/3));
            int addExtra=(minYBetween2Max-maxYOfLine);
            lineBorders[i*2]=maxYOfLine-addExtra;
            lineBorders[i*2+1]=getLocalMax(sumOfBlacks,minYBetween2Max,minYBetween2Max*2-maxYOfLine)+addExtra;
            //lineBorders[i*2]=0;
            //lineBorders[i*2+1]=0;
        }
        //System.out.println("Step 6 Start Of Page:"+lineBorders[0]);
        //System.out.println("Step 6 End Of Page:"+lineBorders[NUM_OF_LINES*2-1]);
        startY=lineBorders[0];
        endY=lineBorders[NUM_OF_LINES*2-1];
        //Now repeat steps 4-6 with new values of start & end
        heightOfLine=(float)(endY-startY)/NUM_OF_LINES;
        //System.out.println(heightOfLine);
        //Step 5 - fine tune border of each line - by local minimum
        centerOfLines = new float[NUM_OF_LINES+1];
        centerOfLines[0]=startY;
        centerOfLines[NUM_OF_LINES]=endY;
        for (int i=1;i<NUM_OF_LINES;i++) {
            centerOfLines[i]=centerOfLines[i-1]+heightOfLine;
        }
        checkMinArroundCenter=(int)(heightOfLine/CHECK_MINIMUM_ARROUND_CENTER_FACTOR);
        for (int i=1;i<NUM_OF_LINES;i++) {
            int min=Integer.MAX_VALUE;
            int minY=(int)centerOfLines[i];
            centerOfLines[i]=getLocalMin(sumOfBlacks,(int)centerOfLines[i]-checkMinArroundCenter,(int)centerOfLines[i]+checkMinArroundCenter);
        }
        //Step 6 - find first max after half and max before half
        for (int i=0;i<NUM_OF_LINES;i++) {
            y=(int)centerOfLines[i];
            int maxYOfLine=getLocalMax(sumOfBlacks,y,y+(int)(heightOfLine/1.5f));
            int minYBetween2Max=getLocalMin(sumOfBlacks,maxYOfLine,maxYOfLine+(int)(heightOfLine/3));
            int addExtra=(minYBetween2Max-maxYOfLine);
            //System.out.println("extra="+addExtra);
            //int addExtra=0;
            lineBorders[i*2]=maxYOfLine-addExtra;
            lineBorders[i*2+1]=getLocalMax(sumOfBlacks,minYBetween2Max,minYBetween2Max*2-maxYOfLine)+addExtra/2;
        }
        /*if (true) {
            return lineBorders;
        }*/

        //Last Step calculate avg of line
        int sum=0;
        for (int i=0;i<lineBorders.length;i+=2) {
            int lineHeight=lineBorders[i+1]-lineBorders[i];
            sum+=lineHeight;
            //System.out.println(String.format("%d: %d",(i/2),lineBorders[i+1]-lineBorders[i]));
        }
        int avgLine=sum/(lineBorders.length/2);
        //System.out.println(String.format("Average: %d",avgLine));
        for (int i=0;i<lineBorders.length;i+=2) {
            int lineHeight=lineBorders[i+1]-lineBorders[i];
            int gap=(lineHeight-avgLine)/2;
            lineBorders[i]+=gap;
            lineBorders[i+1]-=gap;
        }


        //Private Fix For empty line
        List<Integer> noEmptyLines=new ArrayList<>();
        noEmptyLines.add(lineBorders[0]);
        noEmptyLines.add(lineBorders[1]);
        for (int i=2;i<lineBorders.length-2;i+=2) {
            if (lineBorders[i]<lineBorders[i-1]) {
                continue;
            }
            noEmptyLines.add(lineBorders[i]);
            noEmptyLines.add(lineBorders[i+1]);
        }
        noEmptyLines.add(lineBorders[lineBorders.length-2]);
        noEmptyLines.add(lineBorders[lineBorders.length-1]);
        lineBorders=noEmptyLines.stream().mapToInt(i -> i).toArray();
        userProfileHolder.setSpaceBetweenLines(lineBorders[2]-lineBorders[1]);
        //userProfileHolder.setExtraWrittenOnSpaceSize((int)(avgLine/2));
        userProfileHolder.setExtraWrittenOnSpaceSize(lineBorders[2]-lineBorders[1]);
        return lineBorders;
    }

    private int getLocalMax(int[] array, int idx1, int idx2) {
        int max=Integer.MIN_VALUE;
        int index=idx1;
        for (int i=idx1;i<=idx2;i++) {
            if (max<array[i]) {
                max=array[i];
                index=i;
            }
        }
        return index;
    }
    private int getLocalMin(int[] array, int idx1, int idx2) {
        int min=Integer.MAX_VALUE;
        int index=idx1;
        for (int i=idx1;i<=idx2;i++) {
            if (min>array[i]) {
                min=array[i];
                index=i;
            }
        }
        return index;
    }
}
