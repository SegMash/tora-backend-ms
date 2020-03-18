package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum ImageStatusEnum {
    PAGE_NOT_LOADED("דף לא נטען למערכת"),
    PAGE_LOADED_PRE_PROCESSED("דף נטען אך עדיין בתהליך עיבוד"),
    PAGE_PROCESSED_READY_FOR_TRAIN("דף עובד בהצלחה מוכן לאימון"),
    PAGE_PROCESSED_FAILED_FOR_TRAIN("דף עובד אך לא נמצא מתאים לאימון"),
    PAGE_PROCESSED_FAIL("עיבוד הדף נכשל"),

    PAGE_PAGINATION_PENDING("דף ממתין לעימוד"),
    PAGE_PRE_PAGINATION("דף בתהליך עימוד"),
    PAGE_PAGINATION_SUCCESS("עימוד הדף הצליח"),
    PAGE_PAGINATION_FAILED("עימוד הדף נכשל"),

    PAGE_PROCESSED_PRE_CLASSIFIED("מתכונן לזיהוי"),
    PAGE_CLASSIFIED("דף עובד וזוהה בהצלחה"),
    PAGE_CLASSIFIED_FAIL("זיהוי הדף נכשל"),

    PAGE_PRE_FINE_THRESHOLD_TUNING("דף ממתין לכוונון בהירות"),
    PAGE_PROCESS_FINE_THRESHOLD_TUNING("דף מבצע כיוונון בהירות"),
    PAGE_PASS_FINE_THRESHOLD_TUNING("דף סיים כוונון בהירות בהצלחה"),
    PAGE_FAIL_FINE_THRESHOLD_TUNING("דף נכשל בכיוונון בהירות");

    String description;
    ImageStatusEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }
}
