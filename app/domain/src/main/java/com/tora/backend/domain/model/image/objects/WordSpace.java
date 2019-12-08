package com.tora.backend.domain.model.image.objects;

import java.io.Serializable;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class WordSpace implements Serializable{
    public int lineNumber;
    public int spaceNumberInLine;
    public int xLeft;
    public int yTop;
    public int width;
    public int height;

    public WordSpace() {}
    public WordSpace(int lineNumber, int spaceNumberInLine, int xLeft, int yTop, int width, int height) {
        this.lineNumber = lineNumber;
        this.spaceNumberInLine = spaceNumberInLine;
        this.xLeft = xLeft;
        this.yTop = yTop;
        this.width = width;
        this.height = height;
    }

    @Override
    public String toString() {
        return String.format("Line %d, Space #%d, Position:(%d,%d) Size:%d Height:%d",lineNumber,spaceNumberInLine,xLeft,yTop,width,height);
    }
}
