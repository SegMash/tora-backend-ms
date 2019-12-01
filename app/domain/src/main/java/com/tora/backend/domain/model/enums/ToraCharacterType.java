package com.tora.backend.domain.model.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/3/2019.
 */
public enum ToraCharacterType {
    ALEF('א',0),
    BET('ב',1),
    GIMEL('ג',2),
    DALET('ד',3),
    HE('ה',4),
    VAV('ו',5),
    ZAYIN('ז',6),
    HET('ח',7),
    TET('ט',8),
    YOD('י',9),
    FINAL_KAF('ך',10),
    KAF('כ',11),
    LAMED('ל',12),
    FINAL_MEM('ם',13),
    MEM('מ',14),
    FINAL_NUN('ן',15),
    NUN('נ',16),
    SAMEKH('ס',17),
    AYIN('ע',18),
    FINAL_PE('ף',19),
    PE('פ',20),
    FINAL_TZADI('ץ',21),
    TZADI('צ',22),
    QOF('ק',23),
    RESH('ר',24),
    SHIN('ש',25),
    TAV('ת',26);

    Character hebrewLetter;
    int letterIndex;
    Map<Integer,ToraCharacterType> toraCharacterTypeMap=new HashMap<>();

    ToraCharacterType(Character hebrewLetter,int letterIndex) {
        this.hebrewLetter=hebrewLetter;
        this.letterIndex=letterIndex;
        toraCharacterTypeMap.put(letterIndex,this);
    }

    public ToraCharacterType getToraCharacterType(int letterIndex) {
        return toraCharacterTypeMap.get(letterIndex);
    }

    @Override
    public String toString() {
        return String.valueOf(hebrewLetter);
    }

    public static ToraCharacterType forindexNumber(int indexNumber) {
        for (ToraCharacterType toraCharacterType : ToraCharacterType.values()) {
            if (toraCharacterType.letterIndex==indexNumber) {
                return toraCharacterType;
            }
        }
        throw new IllegalArgumentException("Invalid ToraCharacterType value:"+indexNumber);
    }

    public static ToraCharacterType forHebrewName(Character hebrewLetter) {
        for (ToraCharacterType toraCharacterType : ToraCharacterType.values()) {
            if (toraCharacterType.hebrewLetter.equals(hebrewLetter)) {
                return toraCharacterType;
            }
        }
        throw new IllegalArgumentException("Invalid ToraCharacterType value:"+hebrewLetter);
    }

    public int getLetterIndex() {
        return letterIndex;
    }
}
