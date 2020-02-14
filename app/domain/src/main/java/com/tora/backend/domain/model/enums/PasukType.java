package com.tora.backend.domain.model.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public enum PasukType {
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
    DJ("נ",50),
    EA("נא",51),
    EB("נב",52),
    EC("נג",53),
    ED("נד",54),
    EE("נה",55),
    EF("נו",56),
    EG("נז",57),
    EH("נח",58),
    EI("נט",59),
    EJ("ס",60),
    FA("סא",61),
    FB("סב",62),
    FC("סג",63),
    FD("סד",64),
    FE("סה",65),
    FF("סו",66),
    FG("סז",67),
    FH("סח",68),
    FI("סט",69),
    FJ("ע",70),
    GA("עא",71),
    GB("עב",72),
    GC("עג",73),
    GD("עד",74),
    GE("עה",75),
    GF("עו",76),
    GG("עז",77),
    GH("עח",78),
    GI("עט",79),
    GJ("פ",80),
    HA("פא",81),
    HB("פב",82),
    HC("פג",83),
    HD("פד",84),
    HE("פה",85),
    HF("פו",86),
    HG("פז",87),
    HH("פח",88),
    HI("פט",89);

    String hebrewName;
    int pasukNumber;
    Map<Integer,PasukType> pasukTypeMap=new HashMap<>();

    PasukType(String hebrewName,int pasukNumber) {
        this.hebrewName=hebrewName;
        this.pasukNumber=pasukNumber;
        pasukTypeMap.put(pasukNumber,this);
    }

    public PasukType getPerekType(int pasukNum) {
        return pasukTypeMap.get(pasukNum);
    }

    public int getPasukNumber() {return pasukNumber;}
    @Override
    public String toString() {
        return hebrewName;
    }

    public static PasukType forHebrewName(String hebrewName) {
        for (PasukType pasukType : PasukType.values()) {
            if (pasukType.hebrewName.equals(hebrewName)) {
                return pasukType;
            }
        }
        throw new IllegalArgumentException("Invalid PasukType value:"+hebrewName);
    }
}
