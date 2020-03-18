package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class TrainRequest implements Serializable {
    private int numOfRequests;
    private int psn;
    private byte[] matrixBytes;
    private Set<ToraCharacterType> specificLetters=null;
    private NeuralNetworkEnum neuralNetworkEnum;
    private int part;
    private int crossValidationPercent;
    private boolean override;

    public TrainRequest() {}
    public TrainRequest(int numOfRequests, int psn, byte[] matrixBytes, Set<ToraCharacterType> specificLetters, NeuralNetworkEnum neuralNetworkEnum, int part, int crossValidationPercent, boolean override) {
        this.numOfRequests = numOfRequests;
        this.psn = psn;
        this.matrixBytes = matrixBytes;
        this.specificLetters = specificLetters;
        this.neuralNetworkEnum=neuralNetworkEnum;
        this.part = part;
        this.crossValidationPercent = crossValidationPercent;
        this.override = override;
    }

    public int getNumOfRequests() {
        return numOfRequests;
    }

    public int getPsn() {
        return psn;
    }

    public byte[] getMatrixBytes() {
        return matrixBytes;
    }

    public Set<ToraCharacterType> getSpecificLetters() {
        return specificLetters;
    }

    public NeuralNetworkEnum getNeuralNetworkEnum() {
        return neuralNetworkEnum;
    }

    public int getPart() {
        return part;
    }

    public int getCrossValidationPercent() {
        return crossValidationPercent;
    }

    public boolean isOverride() {
        return override;
    }
}
