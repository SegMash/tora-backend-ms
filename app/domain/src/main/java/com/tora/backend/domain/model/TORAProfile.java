package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/17/2019.
 */
@Deprecated
public class TORAProfile implements Serializable{
    NosachType nosachType;
    int threshold;
    int letterAvgWidth;
    Map<ToraCharacterType,Map<PointEnum,List<Point>>> mapOfMapListPoints=new HashMap();
    Map<ToraCharacterType,Map<PointEnum,Point>> mapOfMapAvgPoints=new HashMap();

    public TORAProfile(NosachType nosachType, int threshold, int letterAvgWidth) {
        this.nosachType = nosachType;
        this.threshold = threshold;
        this.letterAvgWidth = letterAvgWidth;
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    public void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
    }

    public int getThreshold() {
        return threshold;
    }

    public void setThreshold(int threshold) {
        this.threshold = threshold;
    }

    public Map<ToraCharacterType, Map<PointEnum, List<Point>>> getMapOfMapListPoints() {
        return mapOfMapListPoints;
    }

    public void setMapOfMapListPoints(Map<ToraCharacterType, Map<PointEnum, List<Point>>> mapOfMapListPoints) {
        this.mapOfMapListPoints = mapOfMapListPoints;
    }

    public Map<ToraCharacterType, Map<PointEnum, Point>> getMapOfMapAvgPoints() {
        return mapOfMapAvgPoints;
    }

    public void setMapOfMapAvgPoints(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        this.mapOfMapAvgPoints = mapOfMapAvgPoints;
    }

    public void setLetterAvgWidth(int letterAvgWidth) {
        this.letterAvgWidth = letterAvgWidth;
    }

    public int getLetterAvgWidth() {
        return letterAvgWidth;
    }

}
