package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum TrainStatusEnum {
    TRAIN_IN_PROC("אימון התחיל. אנא המתן"),
    TRAIN_SUCESS("אימון עבר בהצלחה"),
    TRAIN_FAILED("אימון נכשל"),
    TRAIN_NO_LETTERS("אימון נכשל. לא חולצו תוים מהעמודים");

    String description;
    TrainStatusEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }
}
