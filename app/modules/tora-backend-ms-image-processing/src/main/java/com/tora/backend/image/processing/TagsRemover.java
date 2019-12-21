package com.tora.backend.image.processing;

import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.image.objects.Grid;
import com.tora.backend.domain.model.image.objects.LetterInfo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 10/12/2019.
 */
@Component
public class TagsRemover {
    public void removeTagsFromGrid(Grid grid, LetterInfo letterInfo) {
        int minSizeOfTag=9;
        int maxWidthOfTag=11;
        int maxTagWidthWhenNotInRelatedPlace=11;
        int notTagY=0;
        float ignoreOnTagRelatedPlace=0.2f;
        Map<Integer,java.util.List<Tag>> tagMap=new HashMap<>();
        for (int y = 0; y < letterInfo.ySize; y++) {
            int blacks=0;
            int tagXStart=-1, tagXEnd=-1;
            for (int x = 0; x < letterInfo.xSize; x++) {
                if (grid.data[letterInfo.left - grid.xLeft + x][letterInfo.top - grid.yTop + y] == letterInfo.number) {
                    if (tagXStart==-1) {
                        tagXStart=x;
                    }
                    tagXEnd=x;
                    blacks++;
                }
                if (grid.data[letterInfo.left - grid.xLeft + x][letterInfo.top - grid.yTop + y] != letterInfo.number
                        || x==letterInfo.xSize-1) {
                    int centerXOfTag=(tagXEnd-tagXStart)/2+tagXStart;
                    float relXPlace=(float)centerXOfTag/letterInfo.xSize;
                    if (blacks<=maxWidthOfTag && tagXStart!=-1) { //need to save a tag
                        if (relXPlace>=ignoreOnTagRelatedPlace || blacks<=maxTagWidthWhenNotInRelatedPlace) {
                            Tag tag = new Tag(tagXStart, tagXEnd, y, y);
                            java.util.List<Tag> tagList;
                            if (tagMap.containsKey(y)) {
                                tagList = tagMap.get(y);
                            } else {
                                tagList = new ArrayList<>();
                            }
                            tagList.add(tag);
                            tagMap.put(y, tagList);
                        } else {
                            if (blacks>maxTagWidthWhenNotInRelatedPlace && notTagY==0) {
                                notTagY = y;
                            }
                        }
                        tagXStart = -1;
                        blacks = 0;
                    } else {
                        if (blacks>maxWidthOfTag) {
                            if (notTagY==0) {
                                notTagY=y;
                            }
                        }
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
        int numOfTags=0;
        for (Tag tag : allTags) {
            if (!tag.isMerged() && tag.getHeight()>=minSizeOfTag && tag.getStartY()<notTagY) {
                removeTagFromGrid(grid,letterInfo,tag);
                numOfTags++;
            }
        }
        if (numOfTags>0) {
            calculateNewTopOfLetter(grid,letterInfo);
        }
        if (grid.mapLetterNumToLetterIndication!=null) {
            for (List<LetterIndication> letterIndications : grid.mapLetterNumToLetterIndication.values()) {
                for (LetterIndication letterIndication : letterIndications) {
                    for (LetterInfo letterInfo1 : letterIndication.getSecondaryGrid().letterInfoList) {
                        removeTagsFromGrid(letterIndication.getSecondaryGrid(),letterInfo1);
                    }
                }

            }
        }
        //System.out.println(numOfTags);
    }


    private void removeTagFromGrid(Grid grid, LetterInfo letterInfo, Tag tag) {
        for (int y = 0; y < letterInfo.ySize; y++) {
            for (int x = 0; x < letterInfo.xSize; x++) {
                if (grid.data[letterInfo.left - grid.xLeft + x][letterInfo.top - grid.yTop + y] == letterInfo.number) {
                    if (tag.getStartY()<=y &&
                            tag.getEndY()>=y &&
                            tag.getMinX()<=x &&
                            tag.getMaxX()>=x) {
                        grid.data[letterInfo.left - grid.xLeft + x][letterInfo.top - grid.yTop + y]=-1;
                    }
                }
            }
        }
    }

    private void calculateNewTopOfLetter(Grid grid,LetterInfo letterInfo) {
        int topOfLetter=Integer.MAX_VALUE;
        for (int y = 0; y < letterInfo.ySize; y++) {
            for (int x = 0; x < letterInfo.xSize; x++) {
                if (grid.data[letterInfo.left - grid.xLeft + x][letterInfo.top - grid.yTop + y] == letterInfo.number) {
                    if (topOfLetter>y) {
                        topOfLetter=y;
                    }
                }
            }
        }
        letterInfo.top+=topOfLetter;
        letterInfo.ySize=letterInfo.bottom-letterInfo.top;
    }
}
