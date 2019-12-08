package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.TrainStatusEnum;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainResults implements Serializable{
    private List<Integer> pages;
    private TrainStatusEnum trainStatusEnum;
    private double crossValidationResult;


    public TrainResults() {}

    public TrainResults(List<Integer> pages, TrainStatusEnum trainStatusEnum, double crossValidationResult) {
        this.pages = pages;
        this.trainStatusEnum = trainStatusEnum;
        this.crossValidationResult = crossValidationResult;
    }

    public List<Integer> getPages() {
        return pages;
    }

    public void setPages(List<Integer> pages) {
        this.pages = pages;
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
