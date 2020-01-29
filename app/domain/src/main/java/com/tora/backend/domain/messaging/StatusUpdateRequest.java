package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.model.image.ImageMetadata;

import java.io.Serializable;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class StatusUpdateRequest implements Serializable{
    private ImageMetadata imageMetadata;
    private ImageStatusEnum imageStatusEnum;

    public StatusUpdateRequest() {}

    public StatusUpdateRequest(ImageMetadata imageMetadata, ImageStatusEnum imageStatusEnum) {
        this.imageMetadata = imageMetadata;
        this.imageStatusEnum = imageStatusEnum;
    }

    public ImageMetadata getImageMetadata() {
        return imageMetadata;
    }

    public void setImageMetadata(ImageMetadata imageMetadata) {
        this.imageMetadata = imageMetadata;
    }

    public ImageStatusEnum getImageStatusEnum() {
        return imageStatusEnum;
    }

    public void setImageStatusEnum(ImageStatusEnum imageStatusEnum) {
        this.imageStatusEnum = imageStatusEnum;
    }
}
