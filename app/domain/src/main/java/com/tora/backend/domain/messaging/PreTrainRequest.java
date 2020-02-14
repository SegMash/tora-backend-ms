package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class PreTrainRequest implements Serializable{

    private int psn;
    private int numOfRequests;
    private int maxPerLetter;
    private Set<ToraCharacterType> specificLetters=null;
    private NeuralNetworkEnum neuralNetworkEnum=NeuralNetworkEnum.TORA_LETTERS;
    private boolean firstPage=false;
    private int part;

    public PreTrainRequest() {}

    public PreTrainRequest(int psn, int numOfRequests, int maxPerLetter,int part) {
        this.psn = psn;
        this.numOfRequests = numOfRequests;
        this.maxPerLetter = maxPerLetter;
        this.part = part;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public int getNumOfRequests() {
        return numOfRequests;
    }

    public void setNumOfRequests(int numOfRequests) {
        this.numOfRequests = numOfRequests;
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

    public NeuralNetworkEnum getNeuralNetworkEnum() {
        return neuralNetworkEnum;
    }

    public void setNeuralNetworkEnum(NeuralNetworkEnum neuralNetworkEnum) {
        this.neuralNetworkEnum = neuralNetworkEnum;
    }

    public boolean isFirstPage() {
        return firstPage;
    }

    public void setFirstPage(boolean firstPage) {
        this.firstPage = firstPage;
    }

    public int getPart() {
        return part;
    }

    public void setPart(int part) {
        this.part = part;
    }
}
