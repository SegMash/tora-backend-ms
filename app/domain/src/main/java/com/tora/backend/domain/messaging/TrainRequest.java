package com.tora.backend.domain.messaging;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainRequest implements Serializable{

    private List<Integer> includePages;

    public TrainRequest() {}

    public TrainRequest(List<Integer> includePages) {
        this.includePages = includePages;
    }

    public List<Integer> getIncludePages() {
        return includePages;
    }

    public void setIncludePages(List<Integer> includePages) {
        this.includePages = includePages;
    }
}
