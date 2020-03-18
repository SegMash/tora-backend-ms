package com.tora.backend.common.profiles;

/**
 * Created by SEGEVM on 7/10/2019.
 */
public class ImageProcessingConstants {
    public final static String DB_FILES_PATH="SaveWorkDir";
    public static final int COMPARABLE_IMAGE_WIDTH=21;
    public static final int COMPARABLE_IMAGE_HEIGHT=28;
    public static final float NOT_IN_LINE_FACTOR=0.2f;

    public static final int MAX_LETTERS_PER_PAGE=500; //TODO - for training only should be define by nosach type
    public static final int MAX_LETTERS_FOR_PAGING_CLASSIFY=30;

    public static final int DEFAULT_NUM_OF_WORDS=353; //TODO - shold be kepts in profile json
    public static final int MAX_ESTIMATE_PAGE_NUM_OF_LETTERS=500;

    public static final int DEFAULT_FIRST_LINE_SIZE=20;

    //public static final int IMAGE_SCALE_FOR_DB=3;
}
