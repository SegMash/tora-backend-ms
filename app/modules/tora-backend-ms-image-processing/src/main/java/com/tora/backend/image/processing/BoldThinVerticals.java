package com.tora.backend.image.processing;

import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.image.objects.LetterInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 10/12/2019.
 */
@Component
public class BoldThinVerticals {
    private final UserProfileHolder userProfileHolder;
    @Autowired
    public BoldThinVerticals(final UserProfileHolder userProfileHolder) {
        this.userProfileHolder=userProfileHolder;
    }

    public BufferedImage scaleLDRT(BufferedImage image, LetterInfo letterInfo) {
        int black=Color.BLACK.getRGB();
        //Step1 - create map of vertical strips
        java.util.Map<Integer,Integer> mapOfStrips = new LinkedHashMap<>();
        for (int x = 0; x < image.getWidth(); x++) {
            int countBlackStrips=0;
            boolean inBlackStrip=false;
            boolean foundMoreThanOneStrip=false;
            for (int y = 0; y < image.getHeight(); y++) {
                if (image.getRGB(x,y)==black) {
                    if (countBlackStrips>0 && !inBlackStrip) {
                        foundMoreThanOneStrip=true;
                        break;
                    }
                    inBlackStrip=true;
                    countBlackStrips++;
                } else { //white
                    inBlackStrip=false;
                }
            }
            if (!foundMoreThanOneStrip && countBlackStrips>0) {
                mapOfStrips.put(x,countBlackStrips);
            }
        }

        //Step2 - map of sections
        Map<Integer,Integer> mapOfSections=new LinkedHashMap<>();
        boolean inSection=false;
        int prevStrip=1;
        int xStart=0;
        for (int x = 0; x < image.getWidth(); x++) {
            int curruentStrip=0;
            if (mapOfStrips.get(x)!=null) {
                curruentStrip=mapOfStrips.get(x);
                if (!inSection) {
                    inSection=true;
                    xStart=x;
                } else { //in section - checking jump
                    float rel=(float)prevStrip/curruentStrip;
                    if (rel>2 || rel<0.5f) { //too big jump - need to open new section
                        inSection=false;
                        mapOfSections.put(xStart,x);
                    }
                }
            } else {
                if (inSection) {
                    inSection=false;
                    mapOfSections.put(xStart,x-1);
                }
            }
            prevStrip=curruentStrip;
        }
        if (mapOfSections.size()==0) {
            mapOfSections.put(0,image.getWidth()-1);
        }

        int maxSectionSize=0;
        int maxSectionStart=0;
        for (int startX : mapOfSections.keySet()) {
            int sizeOfSection=mapOfSections.get(startX)-startX+1;
            if (maxSectionSize<sizeOfSection) {
                maxSectionSize=sizeOfSection;
                maxSectionStart=startX;
            }
        }

        int averageOfLetterWidth=userProfileHolder.getUserProfile().getAverageOfLetterWidth();

        BufferedImage subImage1=null;
        BufferedImage subImage3=null;
        if (maxSectionStart>0) {
            subImage1 = image.getSubimage(0, 0, maxSectionStart, image.getHeight());
        }
        BufferedImage subImage2=null;
        try {
            subImage2 = image.getSubimage(maxSectionStart, 0, (mapOfSections.get(maxSectionStart) - maxSectionStart) + 1, image.getHeight());
        } catch (RuntimeException e) {
            System.out.println("Check here!");
        }
        try {
            if (mapOfSections.get(maxSectionStart) < image.getWidth()) {
                subImage3 = image.getSubimage(mapOfSections.get(maxSectionStart), 0, image.getWidth() - mapOfSections.get(maxSectionStart), image.getHeight());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        if ((subImage1!=null && subImage2.getWidth()<subImage1.getWidth()) || (subImage3!=null && subImage2.getWidth()<subImage3.getWidth())) {
            return shrinkLetter(image,averageOfLetterWidth);
        }
        //Step3 - shrink to averageOfLetterWidth*2;
        int shrink1Size=(int)(1.5f*averageOfLetterWidth);
        int minMiddleWidth=10; //yes 10 pixeles. TODO - find better solution for wide letters
        if (subImage1!=null && subImage3!=null) {
            if (shrink1Size - subImage1.getWidth() - subImage3.getWidth() < minMiddleWidth) {
                shrink1Size = subImage1.getWidth() + subImage3.getWidth() + minMiddleWidth;
            }
        }
        BufferedImage imgLetter=new BufferedImage(shrink1Size, image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        imgLetter.getGraphics().setColor(Color.WHITE);
        imgLetter.getGraphics().fillRect(0,0,shrink1Size, image.getHeight());

        if (subImage1!=null && subImage3!=null) {
            int newSize = shrink1Size - subImage1.getWidth() - subImage3.getWidth();
            if (newSize<1) {
                return shrinkLetter(image,averageOfLetterWidth);
            }
            Image subImageScaled = subImage2.getScaledInstance(newSize, image.getHeight(), Image.SCALE_SMOOTH);
            imgLetter.getGraphics().drawImage(subImage1, 0, 0, null);
            imgLetter.getGraphics().drawImage(subImageScaled, maxSectionStart, 0, null);
            imgLetter.getGraphics().drawImage(subImage3, (maxSectionStart + subImageScaled.getWidth(null)), 0, null);
            if (letterInfo.letterIdxInPage==1330) {
                System.out.println(subImage1.getWidth());
                System.out.println(subImage2.getWidth());
                System.out.println(subImage3.getWidth());
            }
        } else if (subImage1==null && subImage3!=null) {
            int newSize = shrink1Size - subImage3.getWidth();
            if (newSize<1) {
                return shrinkLetter(image,averageOfLetterWidth);
            }
            Image subImageScaled = subImage2.getScaledInstance(newSize, image.getHeight(), Image.SCALE_SMOOTH);
            imgLetter.getGraphics().drawImage(subImageScaled, 0, 0, null);
            imgLetter.getGraphics().drawImage(subImage3, subImageScaled.getWidth(null), 0, null);
        } else if (subImage1!=null && subImage3==null) {
            int newSize = shrink1Size - subImage1.getWidth();
            if (newSize<1) {
                return shrinkLetter(image,averageOfLetterWidth);
            }
            Image subImageScaled = subImage2.getScaledInstance(newSize, image.getHeight(), Image.SCALE_SMOOTH);
            imgLetter.getGraphics().drawImage(subImage1, 0, 0, null);
            imgLetter.getGraphics().drawImage(subImageScaled, maxSectionStart, 0, null);
        } else {
            Image subImageScaled = subImage2.getScaledInstance(averageOfLetterWidth, image.getHeight(), Image.SCALE_SMOOTH);
            imgLetter.getGraphics().drawImage(subImageScaled, 0, 0, null);
        }
        return shrinkLetter(imgLetter,averageOfLetterWidth);
    }


    public BufferedImage shrinkLetter(BufferedImage image, int averageOfLetterWidth) {
        BufferedImage imgLetter=new BufferedImage(averageOfLetterWidth, image.getHeight(), BufferedImage.TYPE_BYTE_BINARY);
        imgLetter.getGraphics().setColor(Color.WHITE);
        imgLetter.getGraphics().fillRect(0,0,averageOfLetterWidth, image.getHeight());

        int widthOfHalf = averageOfLetterWidth / 2;
        int shrinkHalfFactor = 2;
        Image subImageLeft = image.getSubimage(0, 0, image.getWidth() / shrinkHalfFactor, image.getHeight());
        Image subImageRight = image.getSubimage((image.getWidth() / shrinkHalfFactor), 0, image.getWidth() - (image.getWidth() / shrinkHalfFactor), image.getHeight());
        subImageLeft = subImageLeft.getScaledInstance(widthOfHalf - 2, image.getHeight(), Image.SCALE_SMOOTH);
        subImageRight = subImageRight.getScaledInstance(widthOfHalf - 2, image.getHeight(), Image.SCALE_SMOOTH);
        imgLetter.getGraphics().drawImage(subImageLeft, 2, 0, null);
        imgLetter.getGraphics().drawImage(subImageRight, subImageLeft.getWidth(null) + 2, 0, null);
        return imgLetter;
    }

    public void process(BufferedImage image,float boldFactor) {
        int minHeightOfVertical=3; //TODO - this should be calculate from image size
        int maxWidthOfVertical=2; //TODO - this should be calculate from image size
        int black=Color.BLACK.getRGB();
        Map<Integer,java.util.List<Tag>> tagMap=new HashMap<>();
        for (int y = 0; y < image.getHeight(); y++) {
            int blacks=0;
            int tagXStart=-1, tagXEnd=-1;
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x,y)==black) {
                    if (tagXStart==-1) {
                        tagXStart=x;
                    }
                    tagXEnd=x;
                    blacks++;
                }
                if (image.getRGB(x,y)!=black || x==image.getWidth()-1) {
                    if (blacks<=maxWidthOfVertical && tagXStart!=-1) { //need to save a tag
                        Tag tag = new Tag(tagXStart, tagXEnd, y, y);
                        java.util.List<Tag> tagList;
                        if (tagMap.containsKey(y)) {
                            tagList = tagMap.get(y);
                        } else {
                            tagList = new ArrayList<>();
                        }
                        tagList.add(tag);
                        tagMap.put(y, tagList);
                        tagXStart = -1;
                        blacks = 0;
                    }
                }
            }
            //Now try to merge tags
            if (tagMap.containsKey(y-1) && tagMap.containsKey(y)) {
                for (Tag tag : tagMap.get(y)) {
                    for (Tag prevTag : tagMap.get(y - 1)) {
                        if (tag.mergePrevTagIfCommon(prevTag)) {
                            prevTag.setMerged(true);
                        }
                    }
                }
            }
        }
        //Now check how much tags which not merged & have nin size we have
        java.util.List<Tag> allTags=new ArrayList<>();
        for (java.util.List<Tag> tags : tagMap.values() ) {
            for (Tag tag : tags) {
                if (!tag.isMerged()) {
                    allTags.add(tag);
                }
            }
        }

        for (Tag tag : allTags) {
            if (!tag.isMerged() && tag.getHeight()>=minHeightOfVertical) {
                boldVerticalLine(image,tag,boldFactor);
            }
        }
    }

    private void boldVerticalLine(BufferedImage image, Tag tag,float boldFactor) {
        int black=Color.BLACK.getRGB();
        java.util.List<com.tora.backend.domain.model.Point> pointList=new ArrayList();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getRGB(x,y)==black) {
                    if (tag.getStartY()<=y &&
                            tag.getEndY()>=y &&
                            tag.getMinX()<=x &&
                            tag.getMaxX()>=x) {
                        //check what's the width of the 'tag' here
                        if (((x>0 && image.getRGB(x-1,y)!=black)) || (x<image.getWidth()-1 && image.getRGB(x+1,y)!=black)) {
                            int tagWidth = 1;
                            int xx = x;
                            while (xx>=0 && image.getRGB(xx--, y) == black) {
                                tagWidth++;
                            }
                            xx = x+1;
                            while (xx<image.getWidth() && image.getRGB(xx++, y) == black) {
                                tagWidth++;
                            }
                            float bold=(tagWidth*(boldFactor-1))/2;
                            boolean boldOnlyLeft=false;
                            if (bold<2) {
                                boldOnlyLeft=true;

                            }
                            bold=(int)bold;
                            if ((x > 0 && image.getRGB(x - 1, y) != black)) {
                                int xb = x - 1;
                                for (int b = 0; b < bold & xb >= 0; b++) {
                                    pointList.add(new com.tora.backend.domain.model.Point(xb, y));
                                    xb--;
                                }
                            }
                            if (!boldOnlyLeft) {
                                if (x < image.getWidth() - 1 && image.getRGB(x + 1, y) != black) {
                                    int xb = x + 1;
                                    for (int b = 0; b < bold & xb < image.getWidth(); b++) {
                                        pointList.add(new com.tora.backend.domain.model.Point(xb, y));
                                        xb++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        for (com.tora.backend.domain.model.Point p : pointList ) {
            image.setRGB(p.getX(),p.getY(),black);
        }
    }
}
