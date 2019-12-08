package com.tora.backend.domain.model.image.objects;

import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.io.Serializable;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class LetterInfo implements Serializable{
    public int number;
    public int right;
    public int left;
    public int top;
    public int bottom;
    public int xSize;
    public int ySize;
    public boolean doNotCheckImage=false;
    public ToraCharacterType toraCharacterType;
    public int letterIdxInPage;

    public LetterInfo() {}
    public LetterInfo(int number, int right, int left, int top, int bottom) {
        this.number = number;
        this.right = right;
        this.left = left;
        this.top = top;
        this.bottom = bottom;
        this.xSize=right-left+1;
        this.ySize=bottom-top+1;
    }

    public ToraCharacterType getToraCharacterType() {
        return toraCharacterType;
    }

    public void setToraCharacterType(ToraCharacterType toraCharacterType) {
        this.toraCharacterType = toraCharacterType;
    }
}
