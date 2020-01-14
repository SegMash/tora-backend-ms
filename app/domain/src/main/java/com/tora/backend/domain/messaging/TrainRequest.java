package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainRequest implements Serializable{

    private Set<Integer> includePages;
    private int maxPerLetter;
    private Set<ToraCharacterType> specificLetters=null;

    public TrainRequest() {}

    public TrainRequest(Set<Integer> includePages, int maxPerLetter) {
        this.includePages = includePages;
        this.maxPerLetter = maxPerLetter;
    }

    public Set<Integer> getIncludePages() {
        return includePages;
    }

    public void setIncludePages(Set<Integer> includePages) {
        this.includePages = includePages;
    }

    public int getMaxPerLetter() {
        return maxPerLetter;
    }

    public void setMaxPerLetter(int maxPerLetter) {
        this.maxPerLetter = maxPerLetter;
    }

    public Set<ToraCharacterType> getSpecificLetters() {
        return specificLetters;
    }

    public void setSpecificLetters(Set<ToraCharacterType> specificLetters) {
        this.specificLetters = specificLetters;
    }

    public void addSpecificLetters(ToraCharacterType specificLetter) {
        if (this.specificLetters==null) {
            this.specificLetters=new HashSet<>();
        }
        this.specificLetters.add(specificLetter);
    }
}
