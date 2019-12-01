package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.PasukType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class Pasuk {
    PasukType pasukType;
    Map<Integer, Word> wordMap=new LinkedHashMap<>();
    int wordCount;

    public Pasuk(PasukType pasukType) {
        this.pasukType = pasukType;
    }

    public PasukType getPasukType() {
        return pasukType;
    }

    public void setPasukType(PasukType pasukType) {
        this.pasukType = pasukType;
    }

    public Map<Integer, Word> getWordMap() {
        return wordMap;
    }

    public void setWordMap(Map<Integer, Word> wordMap) {
        this.wordMap = wordMap;
    }

    public void addWord(Word word) {
        this.wordMap.put(word.getIndex(),word);
        if (word.isRealWord) {
            wordCount++;
        }
    }

    public int getRealWords() {
        return wordCount;
    }

    @Override
    public String toString() {
        StringBuilder sb=new StringBuilder();
        //sb.append(wordCount);
        //sb.append("\t\t\t");
        for (Word word : wordMap.values()) {
            sb.append(word).append(' ');
        }
        //sb.append('\n');
        return sb.toString().trim();
    }

    public String getSubString(int wordIdx) {
        StringBuilder sb=new StringBuilder();
        int wrdIdx=1;
        for (Word word : wordMap.values()) {
            if (wrdIdx++>=wordIdx) {
                sb.append(word).append(' ');
            }
        }
        return sb.toString().trim();
    }
}
