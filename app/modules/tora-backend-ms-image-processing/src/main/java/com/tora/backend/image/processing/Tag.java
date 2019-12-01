package com.tora.backend.image.processing;

/**
 * Created by SEGEVM on 10/12/2019.
 */
public class Tag {
    private int lastStartX;
    private int lastEndX;
    private int startY;
    private int endY;
    private int minX;
    private int maxX;
    private boolean isMerged=false;

    public Tag(int lastStartX, int lastEndX, int startY, int endY) {
        this.lastStartX = lastStartX;
        this.lastEndX = lastEndX;
        this.startY = startY;
        this.endY = endY;
        minX=lastStartX;
        maxX=lastEndX;
    }

    public int getLastStartX() {
        return lastStartX;
    }

    public void setLastStartX(int lastStartX) {
        this.lastStartX = lastStartX;
    }

    public int getLastEndX() {
        return lastEndX;
    }

    public void setLastEndX(int lastEndX) {
        this.lastEndX = lastEndX;
    }

    public int getStartY() {
        return startY;
    }

    public void setStartY(int startY) {
        this.startY = startY;
    }

    public int getEndY() {
        return endY;
    }

    public void setEndY(int endY) {
        this.endY = endY;
    }

    public int getHeight() {
        return (this.endY-this.startY);
    }

    public boolean isMerged() {
        return isMerged;
    }

    public void setMerged(boolean merged) {
        isMerged = merged;
    }

    public int getMinX() {
        return minX;
    }

    public void setMinX(int minX) {
        this.minX = minX;
    }

    public int getMaxX() {
        return maxX;
    }

    public void setMaxX(int maxX) {
        this.maxX = maxX;
    }

    public boolean mergePrevTagIfCommon(Tag tag) {
        if (tag.endY==this.startY-1 &&
                tag.lastStartX<=this.lastEndX &&
                this.lastStartX<=tag.lastEndX) {
            minX=Math.min(tag.minX,this.minX);
            maxX=Math.max(tag.maxX,this.maxX);
            this.startY=tag.startY;
            return true;
        } else {
            return false;
        }
    }
}
