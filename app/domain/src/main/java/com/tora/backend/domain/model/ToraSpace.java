package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.SpaceType;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class ToraSpace extends ToraItem {
    SpaceType spaceType;

    public ToraSpace(int idx, SpaceType spaceType) {
        this.spaceType = spaceType;
        this.setIndex(idx);
    }

    public SpaceType getSpaceType() {
        return spaceType;
    }

    public void setSpaceType(SpaceType spaceType) {
        this.spaceType = spaceType;
    }

    @Override
    public String toString() {
        return " ";
    }
}
