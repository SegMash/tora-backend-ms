package com.tora.backend.domain.model.image.objects;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class LetterRect {
    public int left;
    public int right;

    public LetterRect(int left, int right) {
        this.left = left;
        this.right = right;
    }

    public String toString() {
        return String.format("Letter Rect Position. Left: %d, Right: %d",left,right);
    }
}
