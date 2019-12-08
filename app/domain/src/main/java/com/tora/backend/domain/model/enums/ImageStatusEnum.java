package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum ImageStatusEnum {
    PAGE_NOT_LOADED("דף לא נטען למערכת"),
    PAGE_LOADED_PRE_PROCESSED("דף נטען אך עדיין בתהליך עיבוד"),
    PAGE_PROCESSED_PRE_CLASSIFIED("דף עובד בהצלחה ולפני זיהוי"),
    PAGE_PROCESSED_READY_FOR_TRAIN("דף עובד בהצלחה מוכן לאימון"),
    PAGE_PROCESSED_FAILED_FOR_TRAIN("דף עובד אך לא נמצא מתאים לאימון"),
    PAGE_CLASSIFIED("דף עובד וזוהה בהצלחה"),
    PAGE_PROCESSED_FAIL("עיבוד הדף נכשל"),
    PAGE_CLASSIFIED_FAIL("זיהוי הדף נכשל");

    String description;
    ImageStatusEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }
}
