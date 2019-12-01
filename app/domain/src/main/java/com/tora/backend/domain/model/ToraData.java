package com.tora.backend.domain.model;


import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.NosachType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public class ToraData {
    NosachType nosach;
    long numOfLines;
    Map<HumashType,HumashData> humashDataMap=new LinkedHashMap<>();

    public ToraData(NosachType nosach) {
        this.nosach = nosach;
    }

    public NosachType getNosach() {
        return nosach;
    }

    public void setNosach(NosachType nosach) {
        this.nosach = nosach;
    }

    public Map<HumashType, HumashData> getHumashDataMap() {
        return humashDataMap;
    }

    public void setHumashDataMap(Map<HumashType, HumashData> humashDataMap) {
        this.humashDataMap = humashDataMap;
    }

    public void addHumashData(HumashData humashData) {
        this.humashDataMap.put(humashData.getHumashType(),humashData);
    }

    public HumashData getHumashData(HumashType humashType) {
        return this.humashDataMap.get(humashType);
    }

    public long getNumOfLines() {
        return numOfLines;
    }

    public void setNumOfLines(long numOfLines) {
        this.numOfLines = numOfLines;
    }

    @Override
    public String toString() {
        StringBuilder sb=new StringBuilder();
        for (HumashData humashData : humashDataMap.values()) {
            sb.append(humashData.getHumashType()).append('\n').append(humashData).append('\n');
        }
        return sb.toString();
    }
}
