package com.tora.backend.domain.model;

import java.io.Serializable;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class Point implements Serializable{
    int x;
    int y;


    public Point() {}
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }
}
