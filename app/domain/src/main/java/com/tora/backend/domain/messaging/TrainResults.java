package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.TrainStatusEnum;

import java.io.Serializable;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainResults implements Serializable{
    private Set<Integer> goodPages;
    private Set<Integer> badPages;
    private TrainStatusEnum trainStatusEnum;
    private double crossValidationResult;


    public TrainResults() {}

    public TrainResults(Set<Integer> goodPages, Set<Integer> badPages, TrainStatusEnum trainStatusEnum, double crossValidationResult) {
        this.goodPages = goodPages;
        this.badPages = badPages;
        this.trainStatusEnum = trainStatusEnum;
        this.crossValidationResult = crossValidationResult;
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
}
