package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum ResponseLetterReasonEnum {
    TRAIN_HE_QUF_LETTER1("חצי עליון ה או ק"),
    TRAIN_HE_QUF_LETTER2("חצי תחתון ה או ק"),
    CLASSIFIED_LETTER("אות זוהתה כראוי"),
    MISSING_LETTER("אות חסרה או צמודה בתוך מילה."),
    MISSING_LETTERS("%d אותיות חסרות בתוך מילה"),
    EXTRA_LETTER("אות מיותרת או נתק בתוך אות."),
    EXTRA_LETTERS("%d אותיות מיותרות בתוך מילה"),
    WRONG_LETTER("זוהתה אות שגויה. השווה מול המקור."),
    CUT_LETTER("אות חתוכה"),
    LETTER_COVER_LETTER("אות חופפת מידי לאות שאחריה"),
    DOWN_ATTACHED_LETTERS("אות צמודה לשורה שמתחתיה"),
    UP_ATTACHED_LETTERS("אות צמודה לשורה שמעליה"),
    NOT_INLINE_LETTER("אות לא בגובה הנכון"),
    CORRUPTED_LETTER("אות משובשת או מוחלפת. השווה מול המקור");

    String description;
    ResponseLetterReasonEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }

}
