package com.tora.backend.domain.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class Word {
    int index;
    boolean isRealWord=false;
    int countLetters=0;
    Map<Integer,ToraItem> toraItemMap=new LinkedHashMap<>();

    public Word(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public Map<Integer, ToraItem> getToraItemMap() {
        return toraItemMap;
    }

    public void setToraItemMap(Map<Integer, ToraItem> toraItemMap) {
        this.toraItemMap = toraItemMap;
    }

    public void addToraItem(ToraItem toraItem) {
        this.toraItemMap.put(toraItem.getIndex(),toraItem);
        if (toraItem instanceof ToraCharacter) {
            countLetters++;
            isRealWord=true;
        }
    }

    public boolean isRealWord() {
        return isRealWord;
    }


    public int getCountLetters() {
        return countLetters;
    }

    @Override
    public String toString() {
        StringBuilder sb=new StringBuilder();
        for (ToraItem toraItem : toraItemMap.values()) {
            sb.append(toraItem);
        }
        return sb.toString();
    }
}
