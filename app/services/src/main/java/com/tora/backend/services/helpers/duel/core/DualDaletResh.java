package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualDaletResh extends DuelToraChar {
    public DualDaletResh(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int xRUAvgDalet=mapOfMapAvgPoints.get(ToraCharacterType.DALET).get(PointEnum.POINT_RU).getX();
        int xRDAvgDalet=mapOfMapAvgPoints.get(ToraCharacterType.DALET).get(PointEnum.POINT_RD).getX();
        int widthAvgDalet=xRUAvgDalet-xRDAvgDalet;

        int xRUAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_RU).getX();
        int xRDAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_RD).getX();
        int widthAvgResh=xRUAvgResh-xRDAvgResh;

        float midWidthDaletResh=(float)((widthAvgDalet+widthAvgResh))/2;

        int xRULetter=letterPoints.get(PointEnum.POINT_RU).getX();
        int xRDLetter=letterPoints.get(PointEnum.POINT_RD).getX();
        int widthLetter=xRULetter-xRDLetter;

        if (widthLetter>midWidthDaletResh) {
            return ToraCharacterType.DALET;
        } else {
            return ToraCharacterType.RESH;
        }



    }
}
