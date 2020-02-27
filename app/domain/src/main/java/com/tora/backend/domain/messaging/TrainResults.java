package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;

import java.io.Serializable;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainResults implements Serializable{
    private Set<Integer> goodPages;
    private Set<Integer> badPages;
    private TrainStatusEnum trainStatusEnum;
    private Collection<String> trainStatusEnumParams;
    private double crossValidationResult;
    private Map<ToraCharacterType,Integer> countLettersMap;
    private String hostId;


    public TrainResults() {}

    public TrainResults(Set<Integer> goodPages, Set<Integer> badPages, TrainStatusEnum trainStatusEnum, Collection<String> trainStatusEnumParams, double crossValidationResult,Map<ToraCharacterType,Integer> countLettersMap,String hostId) {
        this.goodPages = goodPages;
        this.badPages = badPages;
        this.trainStatusEnum = trainStatusEnum;
        this.crossValidationResult = crossValidationResult;
        this.countLettersMap=countLettersMap;
        this.trainStatusEnumParams = trainStatusEnumParams;
        this.hostId = hostId;
    }

    public Set<Integer> getGoodPages() {
        return goodPages;
    }

    public void setGoodPages(Set<Integer> goodPages) {
        this.goodPages = goodPages;
    }

    public Set<Integer> getBadPages() {
        return badPages;
    }

    public void setBadPages(Set<Integer> badPages) {
        this.badPages = badPages;
    }

    public TrainStatusEnum getTrainStatusEnum() {
        return trainStatusEnum;
    }

    public void setTrainStatusEnum(TrainStatusEnum trainStatusEnum) {
        this.trainStatusEnum = trainStatusEnum;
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

    public String getHostId() {
        return hostId;
    }
}
