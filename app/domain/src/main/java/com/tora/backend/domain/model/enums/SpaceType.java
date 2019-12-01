package com.tora.backend.domain.model.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/3/2019.
 */
public enum SpaceType {
    PTUCHA('p'),
    SGURA('s'),
    REGULAR('r');

    char c;
    Map<Character,SpaceType> spaceTypeMap=new HashMap<>();
    SpaceType(char c) {
        this.c=c;
        spaceTypeMap.put(c,this);
    }

    public SpaceType getSpaceType(char c) {
        return spaceTypeMap.get(c);
    }

}
