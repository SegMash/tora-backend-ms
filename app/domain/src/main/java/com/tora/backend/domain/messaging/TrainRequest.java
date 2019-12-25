package com.tora.backend.domain.messaging;

import java.io.Serializable;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainRequest implements Serializable{

    private Set<Integer> includePages;
    private int maxPerLetter;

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
}
