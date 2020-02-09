package com.tora.backend.domain.model.image.objects;

import com.tora.backend.domain.model.LetterIndication;
import com.tora.backend.domain.model.Point;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 9/29/2019.
 */
public class Grid implements Serializable, Cloneable{
    public int xLeft;
    public int xRight;
    public int yTop;
    public int yBottom;
    public int[][] data;
    public int numOfLettersInCorrectWord=0;
    public List<LetterInfo> letterInfoList;
    public boolean ignoreTrain=false;
    public WordSpace wordSpace=null;
    public Map<Integer,List<LetterIndication>> mapLetterNumToLetterIndication;
    public Map<Integer,Point> mapLetterToFirstPoint;

    public Grid() {}
    public Grid(int xLeft, int xRight, int yTop, int yBottom) {
        this.xLeft = xLeft;
        this.xRight = xRight;
        this.yTop = yTop;
        this.yBottom = yBottom;
        try {
            data = new int[xRight - xLeft + 1][yBottom - yTop + 1];
        } catch (RuntimeException e) {
            throw e;
        }
        for (int i=0;i<xRight-xLeft+1;i++) {
            for (int j=0;j<yBottom-yTop+1;j++) {
                data[i][j]=0;
            }
        }
        letterInfoList=new ArrayList<>();
        mapLetterNumToLetterIndication=new HashMap<>();
        mapLetterToFirstPoint=new HashMap<>();
    }

    public Grid clone() {
        Grid grid=new Grid(this.xLeft,this.xRight,this.yTop,this.yBottom);
        for (int px=0;px<=grid.xRight-grid.xLeft;px++) {
            System.arraycopy(this.data[px], 0, grid.data[px], 0, this.data[px].length);
        }
        return grid;
    }

    public void printGrid(int jump) {
        String ANSI_RESET = "\u001B[0m";
        String ANSI_BLACK = "\u001B[30m";
        String ANSI_RED = "\u001B[31m";
        String ANSI_GREEN = "\u001B[32m";
        String ANSI_YELLOW = "\u001B[33m";
        String ANSI_BLUE = "\u001B[34m";
        String ANSI_PURPLE = "\u001B[35m";
        String ANSI_CYAN = "\u001B[36m";
        String ANSI_WHITE = "\u001B[37m";
        String[] lettersColor={ANSI_RED,ANSI_GREEN,ANSI_BLUE,ANSI_CYAN,ANSI_PURPLE,ANSI_YELLOW};
        /*for (LetterInfo letterInfo : letterInfoList) {
            System.out.print(ANSI_BLACK+letterInfo.getToraCharacterType());
        }
        System.out.println();*/
        for (int py=0;py<yBottom-yTop+1;py+=jump) {
            for (int px=0;px<xRight-xLeft+1;px++) {
                String colorStr;
                if (data[px][py]==-1) {
                    colorStr=ANSI_WHITE;
                } else if (data[px][py]==0) {
                    colorStr=ANSI_WHITE;
                } else {
                    colorStr=lettersColor[data[px][py] % lettersColor.length];
                }

                //colorStr=ANSI_WHITE;

                System.out.print(colorStr+data[px][py]%10);
            }
            System.out.println();
        }
    }

    public void printGrid() {
        printGrid(2);
    }

}
