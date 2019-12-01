package com.tora.backend.domain.model.image.objects;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class Line {
    public int lineNumber;
    public int yTop;
    public int yBottom;
    public List<Grid> gridList;

    public Line(int lineNumber, int yTop, int yBottom) {
        this.lineNumber=lineNumber;
        this.yTop=yTop;
        this.yBottom=yBottom;
        gridList=new LinkedList<>();
    }

    public void addGrid(Grid grid) {
        this.gridList.add(grid);
    }
}
