package com.tora.backend.domain.model.enums;

/**
 * Created by SEGEVM on 8/5/2019.
 */
public enum PageTrainStatusEnum {
    PRE_TRAIN_PENDING("הכנת הדף לאימון בהמתנה"),
    PRE_TRAIN_IN_PROC("הכנת הדף לאימון בתהליך"),
    PRE_TRAIN_SUCESS("הכנת הדף לאימון הסתיימה"),
    PRE_TRAIN_FAILED("הכנת הדף לאימון נכשלה עקב בעיית מערכת."),
    PAGE_LOAD_FAILED("טעינת הדף נכשלה. יש להעלות את הדף למערכת."),
    PAGE_NOT_ALIGNED("דף %s לא מיושר עם הטקסט הצפוי. הדף הוצא מהאימון."),
    PAGE_TRAIN_BAD("דף לא מתאים לאימון. תוים רבים נכשלו באימון."),
    PAGE_TRAIN_GOOD("הדף עבר אימון");

    String description;
    PageTrainStatusEnum(String desc) {
        this.description=desc;
    }

    @Override
    public String toString() {
        return description;
    }
}
