package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.ImageStatusEnum;

import java.io.Serializable;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class StatusUpdateRequest implements Serializable{
    //private ImageMetadata imageMetadata;
    private int psn;
    private ImageStatusEnum imageStatusEnum;

    public StatusUpdateRequest() {}

    public StatusUpdateRequest(int psn, ImageStatusEnum imageStatusEnum) {
        this.psn = psn;
        this.imageStatusEnum = imageStatusEnum;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public ImageStatusEnum getImageStatusEnum() {
        return imageStatusEnum;
    }

    public void setImageStatusEnum(ImageStatusEnum imageStatusEnum) {
        this.imageStatusEnum = imageStatusEnum;
    }
}
