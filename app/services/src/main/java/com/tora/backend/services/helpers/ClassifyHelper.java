package com.tora.backend.services.helpers;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;
import com.tora.backend.services.helpers.duel.core.*;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import static com.tora.backend.image.processing.ImageHelper.countBlacks;

/**
 * Created by SEGEVM on 10/13/2019.
 */
@Component
public class ClassifyHelper {
    public DuelToraChar getDuelToraChar(LetterResponse letterResponse) {
        switch (letterResponse.getTrained()) {
            /*case HE:
                switch (letterResponse.getClassified()) {
                    case RESH:
                        return new DualReshHe(getPoints(letterResponse.getLetterImage()));
                }*/
            case QOF:
                switch (letterResponse.getClassified()) {
                    case HE:
                        return new DualHeQof(getPoints(letterResponse.getLetterImage()));
                }
            case BET:
                switch (letterResponse.getClassified()) {
                    case TET:
                        return new DualTetBet(getPoints(letterResponse.getLetterImage()));
                    case LAMED:
                        return new DualLamedBet(getPoints(letterResponse.getLetterImage()));
                }
            case VAV:
                switch (letterResponse.getClassified()) {
                    case RESH:
                        return new DualReshVav(getPoints(letterResponse.getLetterImage()));
                }
            case KAF:
                switch (letterResponse.getClassified()) {
                    case NUN:
                        return new DualNunKaf(getPoints(letterResponse.getLetterImage()));
                }
            case RESH:
                switch (letterResponse.getClassified()) {
                    case LAMED:
                        return new DualLLamedResh(getPoints(letterResponse.getLetterImage()));
                    case DALET:
                        return new DualDaletResh(getPoints(letterResponse.getLetterImage()));
                }
            case FINAL_KAF:
                switch (letterResponse.getClassified()) {
                    case RESH:
                        return new DualReshFinalKaf(getPoints(letterResponse.getLetterImage()));
                }
                break;
        }
        return null;
    }

    public Map<PointEnum,Point> getPoints(BufferedImage image) {
        Map<PointEnum,Point> points=new HashMap();
        Point pA=null,pB=null,pC=null,pD=null,pE=null,pF=null,pG=null,pH=null;
        int[] pixels = new int[image.getWidth()];
        //find A,B,C
        for (int y=0;y<image.getHeight();y++) {
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            if (countBlacks(pixels)>0) {
                int x=0;
                while (pixels[x++]!=0);
                pA=new Point(x,y);
                x=pixels.length-1;
                while (pixels[x--]!=0);
                pC=new Point(x,y);
                pB=new Point((pA.getX()+pC.getX())/2,y);
                points.put(PointEnum.POINT_A,pA);
                points.put(PointEnum.POINT_B,pB);
                points.put(PointEnum.POINT_C,pC);
                break;
            }
        }

        //find E,F,G
        for (int y=image.getHeight()-1;y>=0;y--) {
            image.getRaster().getPixels(0, y, image.getWidth(), 1, pixels);
            if (countBlacks(pixels)>0) {
                int x=0;
                while (pixels[x++]!=0);
                pG=new Point(x,y);
                x=pixels.length-1;
                while (pixels[x--]!=0);
                pE=new Point(x,y);
                pF=new Point((pG.getX()+pE.getX())/2,y);
                points.put(PointEnum.POINT_E,pE);
                points.put(PointEnum.POINT_F,pF);
                points.put(PointEnum.POINT_G,pG);
                break;
            }
        }
        //find H
        int yH=(pA.getY()+pG.getY())/2;
        image.getRaster().getPixels(0, yH, image.getWidth(), 1, pixels);
        if (countBlacks(pixels)>0) {
            int x=0;
            while (pixels[x++]!=0);
            pH=new Point(x,yH);
            points.put(PointEnum.POINT_H,pH);
        }
        //find D
        int yD=(pC.getY()+pE.getY())/2;
        image.getRaster().getPixels(0, yD, image.getWidth(), 1, pixels);
        if (countBlacks(pixels)>0) {
            int x=pixels.length-1;
            while (pixels[x--]!=0);
            pD=new Point(x,yD);
            points.put(PointEnum.POINT_D,pD);
        }
        int black=Color.BLACK.getRGB();
        int xL=-1;
        int yL=image.getHeight()/2;
        for (int x=0;x<image.getWidth();x++) {
            if (image.getRGB(x,yL)== black) {
                xL=x;
                break;
            }
        }
        Point pL=new Point(xL,yL);
        points.put(PointEnum.POINT_L,pL);

        int yR=image.getHeight()/2;
        int xR=-1;
        for (int x=image.getWidth()-1;x>=0;x--) {
            if (image.getRGB(x,yR)== black) {
                xR=x;
                break;
            }
        }
        Point pR=new Point(xR,yR);
        points.put(PointEnum.POINT_R,pR);

        yL=-1;
        xL=-1;
        for (int x=0;x<image.getWidth();x++) {
            for (int y=0;y<image.getHeight()/2;y++) {
                if (image.getRGB(x,y)== black) {
                    yL=y;
                    break;
                }
            }
            if (yL!=-1) {
                xL=x;
                break;
            }
        }
        Point pLU=new Point(xL,yL);
        points.put(PointEnum.POINT_LU,pLU);

        yL=-1;
        xL=-1;
        for (int x=0;x<image.getWidth();x++) {
            for (int y=image.getHeight()/2;y<image.getHeight();y++) {
                if (image.getRGB(x,y)== black) {
                    yL=y;
                    break;
                }
            }
            if (yL!=-1) {
                xL=x;
                break;
            }
        }
        Point pLD=new Point(xL,yL);
        points.put(PointEnum.POINT_LD,pLD);


        yR=-1;
        xR=-1;
        for (int x=image.getWidth()-1;x>=0;x--) {
            for (int y=0;y<image.getHeight()/2;y++) {
                if (image.getRGB(x,y)== black) {
                    yR=y;
                    break;
                }
            }
            if (yR!=-1) {
                xR=x;
                break;
            }
        }
        Point pRU=new Point(xR,yR);
        points.put(PointEnum.POINT_RU,pRU);

        yR=-1;
        xR=-1;
        for (int x=image.getWidth()-1;x>=0;x--) {
            for (int y=image.getHeight()/2;y<image.getHeight();y++) {
                if (image.getRGB(x,y)== black) {
                    yR=y;
                    break;
                }
            }
            if (yR!=-1) {
                xR=x;
                break;
            }
        }
        Point pRD=new Point(xR,yR);
        points.put(PointEnum.POINT_RD,pRD);

        return points;
    }
}
