package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum TrainStatusEnum {
    TRAIN_IN_PROC("אימון התחיל. אנא המתן"),
    TRAIN_PARTIAL_FINISHED("אימון הסתיים באופן חלקי"),
    TRAIN_SUCESS("האימון הסתיים בהצלחה!"),
    TRAIN_FAILED("אימון נכשל");

    String description;
    TrainStatusEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }
}
