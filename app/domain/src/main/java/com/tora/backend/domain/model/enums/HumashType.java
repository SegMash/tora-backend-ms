package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 7/2/2019.
 */
public enum HumashType {
    BERESHIT("בראשית"),
    SHMOT("שמות"),
    VAYIKRA("ויקרא"),
    BAMIDBAR("במדבר"),
    DVARIM("דברים"),
    ESTER("אסתר");

    private String hebrewName;
    HumashType(String hebrewName) {
        this.hebrewName=hebrewName;
    }

    public static HumashType forHebrewName(String hebrewName) {
        for (HumashType humashType : HumashType.values()) {
            if (humashType.hebrewName.equals(hebrewName)) {
                return humashType;
            }
        }
        throw new IllegalArgumentException("Invalid HumashType value:"+hebrewName);
    }

    @Override
    public String toString() {
        return hebrewName;
    }
}
