package com.tora.backend.domain.model.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public enum PerekType {
    A("א",1),
    B("ב",2),
    C("ג",3),
    D("ד",4),
    E("ה",5),
    F("ו",6),
    G("ז",7),
    H("ח",8),
    I("ט",9),
    J("י",10),
    AA("יא",11),
    AB("יב",12),
    AC("יג",13),
    AD("יד",14),
    AE("טו",15),
    AF("טז",16),
    AG("יז",17),
    AH("יח",18),
    AI("יט",19),
    AJ("כ",20),
    BA("כא",21),
    BB("כב",22),
    BC("כג",23),
    BD("כד",24),
    BE("כה",25),
    BF("כו",26),
    BG("כז",27),
    BH("כח",28),
    BI("כט",29),
    BJ("ל",30),
    CA("לא",31),
    CB("לב",32),
    CC("לג",33),
    CD("לד",34),
    CE("לה",35),
    CF("לו",36),
    CG("לז",37),
    CH("לח",38),
    CI("לט",39),
    CJ("מ",40),
    DA("מא",41),
    DB("מב",42),
    DC("מג",43),
    DD("מד",44),
    DE("מה",45),
    DF("מו",46),
    DG("מז",47),
    DH("מח",48),
    DI("מט",49),
    DJ("נ",50);

    String hebrewName;
    int perekNumber;
    Map<Integer,PerekType> perekTypeMap=new HashMap<>();

    PerekType(String hebrewName,int perekNumber) {
        this.hebrewName=hebrewName;
        this.perekNumber=perekNumber;
        perekTypeMap.put(perekNumber,this);
    }

    @Override
    public String toString() {
        return hebrewName;
    }

    public PerekType getPerekType(int perekNum) {
        return perekTypeMap.get(perekNum);
    }

    public int getPerekNumber() {return perekNumber;}

    public static PerekType forHebrewName(String hebrewName) {
        for (PerekType perekType : PerekType.values()) {
            if (perekType.hebrewName.equals(hebrewName)) {
                return perekType;
            }
        }
        throw new IllegalArgumentException("Invalid PerekType value:"+hebrewName);
    }
}
