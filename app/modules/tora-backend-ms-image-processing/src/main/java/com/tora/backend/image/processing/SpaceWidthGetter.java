package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import org.springframework.stereotype.Component;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 10/2/2019.
 */
@Component
public class SpaceWidthGetter {
    private final UserProfileHolder userProfileHolder;

    public SpaceWidthGetter(final UserProfileHolder userProfileHolder) {
        this.userProfileHolder=userProfileHolder;
    }

    public void process(BufferedImage image, int[] lineBorders, int expectedNumOfWordsInPage)  {
        List<Integer> allSpaces=new ArrayList();
        if (lineBorders==null) {
            return;
        }
        for (int i=0;i<lineBorders.length;i+=2) {
            int lineBorderUp=lineBorders[i];
            int lineBorderDown=lineBorders[i+1];
            if (lineBorderDown==-1 && lineBorderUp==-1) { //Empty line
                continue;
            }
            boolean inSpace=false ;
            int spaceStart=0;
            int currentSpace=0;
            int[] pixels = new int[lineBorderDown-lineBorderUp+1];
            image.getRaster().getPixels(0, lineBorderUp,1 , (lineBorderDown-lineBorderUp)+1, pixels);
            int startX=0;
            //ignore the space before the first word
            while (countBlacks(pixels)==0 && startX<image.getWidth()) {
                try {
                    image.getRaster().getPixels(startX, lineBorderUp, 1, (lineBorderDown - lineBorderUp) + 1, pixels);
                } catch (RuntimeException e) {
                    throw e;
                }
                startX++;
            }
            for (int x=startX; x<image.getWidth();x++) {
                image.getRaster().getPixels(x, lineBorderUp,1 , (lineBorderDown-lineBorderUp)+1, pixels);
                if (countBlacks(pixels)==0) {
                    if (inSpace) {
                        currentSpace++;
                    } else {
                        inSpace=true;
                        currentSpace=0;
                        spaceStart=x;
                    }
                } else { //find blacks
                    if (inSpace) {
                        allSpaces.add(currentSpace);
                        inSpace=false;
                    }
                }
            }
        }
        SortedMap<Integer,Integer> sortedMap = new TreeMap<>();
        for (int space : allSpaces) {
            Integer countSpaces=sortedMap.get(space);
            if (countSpaces==null) {
                countSpaces=0;
            }
            countSpaces++;
            sortedMap.put(space,countSpaces);
        }


        Integer[] arr=sortedMap.keySet().toArray(new Integer[sortedMap.size()]);
        int numOfLinesForWordCounting=0;
        for (int line : lineBorders) {
            if (line>-1) {
                numOfLinesForWordCounting++;
            }
        }
        numOfLinesForWordCounting/=2;
        int minSpaceBetweenWords=CommonMethods.findIndexOfMinWordSpace(sortedMap,expectedNumOfWordsInPage, numOfLinesForWordCounting, image.getWidth());
        //System.out.println("Minimum Space Between Word:"+minSpaceBetweenWords);
        userProfileHolder.setMinSpaceBetweenWords(minSpaceBetweenWords);
    }
}
