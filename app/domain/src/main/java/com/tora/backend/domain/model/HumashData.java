package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.PerekType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class HumashData {
    HumashType humashType;
    Map<PerekType,Perek> perekMap=new LinkedHashMap<>();
    HumashData nextHumashData;

    public HumashData(HumashType humashType) {
        this.humashType = humashType;
    }

    public HumashType getHumashType() {
        return humashType;
    }

    public void setHumashType(HumashType humashType) {
        this.humashType = humashType;
    }

    public Map<PerekType, Perek> getPerekMap() {
        return perekMap;
    }

    public void setPerekMap(Map<PerekType, Perek> perekList) {
        this.perekMap = perekList;
    }

    public void addPerek(Perek perek) {
        this.perekMap.put(perek.getPerekType(),perek);
    }

    public Perek getPerek(PerekType perekType) {
        return this.perekMap.get(perekType);
    }


    public HumashData getNextHumashData() {
        return nextHumashData;
    }

    public void setNextHumashData(HumashData nextHumashData) {
        this.nextHumashData = nextHumashData;
    }

    @Override
    public String toString() {
        StringBuilder sb=new StringBuilder();
        for (Perek perek : perekMap.values()) {
            sb.append('\t').append(perek.getPerekType()).append('\n').append(perek).append('\n');
        }
        return sb.toString();
    }
}
