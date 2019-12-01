package com.tora.backend.domain.response;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 7/31/2019.
 */
public class ClassifyResponse implements Serializable {
    List<LetterResponse> letterResponses;
    String pagePrefix;
    int psn;



    public ClassifyResponse(int psn) {
        this.psn = psn;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public List<LetterResponse> getLetterResponses() {
        return letterResponses;
    }

    public void setLetterResponses(List<LetterResponse> letterResponses) {
        this.letterResponses = letterResponses;
    }

    public void addLetterResponse(LetterResponse letterResponse) {
        this.letterResponses.add(letterResponse);
    }

    public String getPagePrefix() {
        return pagePrefix;
    }

    public void setPagePrefix(String pagePrefix) {
        this.pagePrefix = pagePrefix;
    }

    public String getRestResponse() {
        StringBuilder sb=new StringBuilder();
        sb.append("{");
        sb.append("\"psn\" : ").append(psn).append(",");
        sb.append("}");
        return sb.toString();
    }
}
