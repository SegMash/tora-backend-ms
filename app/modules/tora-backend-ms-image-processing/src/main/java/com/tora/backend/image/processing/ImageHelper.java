package com.tora.backend.image.processing;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class ImageHelper {
    public static int countBlacks(int[] pixels) {
        int sumOfBlacks=0;
        for (int p : pixels) {
            if (p==0) {
                sumOfBlacks++;
            }
        }
        return sumOfBlacks;
    }
}
