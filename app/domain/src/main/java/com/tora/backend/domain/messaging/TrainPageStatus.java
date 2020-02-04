package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.PageTrainStatusEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.Collection;
import java.util.Map;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainPageStatus implements Serializable{
    private int psn;
    private PageTrainStatusEnum pageTrainStatusEnum;
    private Collection<String> trainStatusEnumParams;
    private double crossValidationResult;
    private Map<ToraCharacterType,Integer> countLettersMap;


    public TrainPageStatus() {}

    public TrainPageStatus(int psn, PageTrainStatusEnum pageTrainStatusEnum, Collection<String> trainStatusEnumParams, double crossValidationResult, Map<ToraCharacterType,Integer> countLettersMap) {
        this.psn=psn;
        this.pageTrainStatusEnum = pageTrainStatusEnum;
        this.crossValidationResult = crossValidationResult;
        this.countLettersMap=countLettersMap;
        this.trainStatusEnumParams = trainStatusEnumParams;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public PageTrainStatusEnum getPageTrainStatusEnum() {
        return pageTrainStatusEnum;
    }

    public void setPageTrainStatusEnum(PageTrainStatusEnum pageTrainStatusEnum) {
        this.pageTrainStatusEnum = pageTrainStatusEnum;
    }

    public double getCrossValidationResult() {
        return crossValidationResult;
    }

    public void setCrossValidationResult(double crossValidationResult) {
        this.crossValidationResult = crossValidationResult;
    }

    public Map<ToraCharacterType, Integer> getCountLettersMap() {
        return countLettersMap;
    }

    public void setCountLettersMap(Map<ToraCharacterType, Integer> countLettersMap) {
        this.countLettersMap = countLettersMap;
    }

    public Collection<String> getTrainStatusEnumParams() {
        return trainStatusEnumParams;
    }

    public void setTrainStatusEnumParams(Collection<String> trainStatusEnumParams) {
        this.trainStatusEnumParams = trainStatusEnumParams;
    }
}
