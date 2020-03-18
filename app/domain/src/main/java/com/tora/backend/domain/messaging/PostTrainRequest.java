package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class PostTrainRequest implements Serializable {
    private double trainingResult;
    private double crossValidationResult;
    private NeuralNetworkEnum neuralNetworkEnum;
    private byte[] nnBytes;
    private Set<ToraCharacterType> filterLetters;
    private Map<Integer,Double> mapPagesCoressValidation=new HashMap<>();
    private int part;
    private int numOfRequets;
    private String hostId;
    private boolean override;


    public PostTrainRequest() {}

    public PostTrainRequest(double trainingResult, double crossValidationResult, NeuralNetworkEnum neuralNetworkEnum, byte[] nnBytes, Set<ToraCharacterType> filterLetters, Map<Integer, Double> mapPagesCoressValidation, int part,int numOfRequets, String hostId, boolean override) {
        this.trainingResult = trainingResult;
        this.crossValidationResult = crossValidationResult;
        this.neuralNetworkEnum = neuralNetworkEnum;
        this.nnBytes = nnBytes;
        this.filterLetters = filterLetters;
        this.mapPagesCoressValidation = mapPagesCoressValidation;
        this.part = part;
        this.numOfRequets = numOfRequets;
        this.hostId = hostId;
        this.override = override;
    }

    public double getTrainingResult() {
        return trainingResult;
    }

    public void setTrainingResult(double trainingResult) {
        this.trainingResult = trainingResult;
    }

    public double getCrossValidationResult() {
        return crossValidationResult;
    }

    public void setCrossValidationResult(double crossValidationResult) {
        this.crossValidationResult = crossValidationResult;
    }

    public NeuralNetworkEnum getNeuralNetworkEnum() {
        return neuralNetworkEnum;
    }

    public void setNeuralNetworkEnum(NeuralNetworkEnum neuralNetworkEnum) {
        this.neuralNetworkEnum = neuralNetworkEnum;
    }

    public byte[] getNnBytes() {
        return nnBytes;
    }

    public void setNnBytes(byte[] nnBytes) {
        this.nnBytes = nnBytes;
    }

    public Set<ToraCharacterType> getFilterLetters() {
        return filterLetters;
    }

    public void setFilterLetters(Set<ToraCharacterType> filterLetters) {
        this.filterLetters = filterLetters;
    }

    public Map<Integer, Double> getMapPagesCoressValidation() {
        return mapPagesCoressValidation;
    }

    public void setMapPagesCoressValidation(Map<Integer, Double> mapPagesCoressValidation) {
        this.mapPagesCoressValidation = mapPagesCoressValidation;
    }

    public int getPart() {
        return part;
    }

    public int getNumOfRequets() {
        return numOfRequets;
    }

    public String getHostId() {
        return hostId;
    }

    public boolean isOverride() {
        return override;
    }
}
