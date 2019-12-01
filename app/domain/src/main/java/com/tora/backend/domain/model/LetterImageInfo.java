package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.response.LetterPlaceResponse;

import java.awt.image.BufferedImage;

/**
 * Created by SEGEVM on 8/8/2019.
 */
public class LetterImageInfo {
    String uuid;
    BufferedImage image;
    ToraCharacterType toraCharacterType;
    LetterPlaceResponse letterPlaceResponse;

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public BufferedImage getImage() {
        return image;
    }

    public void setImage(BufferedImage image) {
        this.image = image;
    }

    public ToraCharacterType getToraCharacterType() {
        return toraCharacterType;
    }

    public void setToraCharacterType(ToraCharacterType toraCharacterType) {
        this.toraCharacterType = toraCharacterType;
    }

    public LetterPlaceResponse getLetterPlaceResponse() {
        return letterPlaceResponse;
    }

    public void setLetterPlaceResponse(LetterPlaceResponse letterPlaceResponse) {
        this.letterPlaceResponse = letterPlaceResponse;
    }
}
