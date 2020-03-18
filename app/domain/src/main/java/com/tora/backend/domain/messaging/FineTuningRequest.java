package com.tora.backend.domain.messaging;

import com.tora.backend.domain.local.UserProfile;
import com.tora.backend.domain.model.enums.FineTuningAlgorithm;

import java.io.Serializable;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class FineTuningRequest implements Serializable{

    private UserProfile userProfile;
    private int psn;
    private int minThreshold;
    private int maxThreshold;
    private int jumpValue;
    private FineTuningAlgorithm algorithm;

    public FineTuningRequest() {}

    public FineTuningRequest(UserProfile userProfile, int psn, int minThreshold, int maxThreshold, int jumpValue, FineTuningAlgorithm algorithm) {
        this.userProfile = userProfile;
        this.psn = psn;
        this.minThreshold = minThreshold;
        this.maxThreshold = maxThreshold;
        this.jumpValue = jumpValue;
        this.algorithm = algorithm;
    }

    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public int getMinThreshold() {
        return minThreshold;
    }

    public void setMinThreshold(int minThreshold) {
        this.minThreshold = minThreshold;
    }

    public int getMaxThreshold() {
        return maxThreshold;
    }

    public void setMaxThreshold(int maxThreshold) {
        this.maxThreshold = maxThreshold;
    }

    public int getJumpValue() {
        return jumpValue;
    }

    public void setJumpValue(int jumpValue) {
        this.jumpValue = jumpValue;
    }

    public FineTuningAlgorithm getAlgorithm() {
        return algorithm;
    }

    public void setAlgorithm(FineTuningAlgorithm algorithm) {
        this.algorithm = algorithm;
    }
}
