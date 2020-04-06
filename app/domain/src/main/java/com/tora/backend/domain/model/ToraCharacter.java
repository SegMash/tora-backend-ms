package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.ToraCharacterType;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class ToraCharacter extends ToraItem {
    ToraCharacterType toraCharacterType;
    boolean isSmall=false;
    boolean isBig=false;

    public ToraCharacter(int idx, ToraCharacterType toraCharacterType, boolean isSmall, boolean isBig) {
        this.setIndex(idx);
        this.toraCharacterType = toraCharacterType;
        this.isSmall = isSmall;
        this.isBig = isBig;
    }

    public ToraCharacterType getToraCharacterType() {
        return toraCharacterType;
    }

    public void setToraCharacterType(ToraCharacterType toraCharacterType) {
        this.toraCharacterType = toraCharacterType;
    }

    public boolean isSmall() {
        return isSmall;
    }

    public void setSmall(boolean small) {
        isSmall = small;
    }

    public boolean isBig() {
        return isBig;
    }

    public void setBig(boolean big) {
        isBig = big;
    }

    @Override
    public String toString() {
        return ""+this.getToraCharacterType();
    }
}
