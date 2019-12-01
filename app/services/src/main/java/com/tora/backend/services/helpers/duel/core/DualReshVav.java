package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualReshVav extends DuelToraChar {
    public DualReshVav(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int xRUAvgVav=mapOfMapAvgPoints.get(ToraCharacterType.VAV).get(PointEnum.POINT_RU).getX();
        int xLUAvgVav=mapOfMapAvgPoints.get(ToraCharacterType.VAV).get(PointEnum.POINT_LU).getX();
        int widthAvgVav=xRUAvgVav-xLUAvgVav;

        int xRUAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_RU).getX();
        int xLUAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_LU).getX();
        int widthAvgResh=xRUAvgResh-xLUAvgResh;

        float midWidthDaletResh=(float)((widthAvgVav+widthAvgResh))/2;

        int xRULetter=letterPoints.get(PointEnum.POINT_RU).getX();
        int xLULetter=letterPoints.get(PointEnum.POINT_LU).getX();
        int widthLetter=xRULetter-xLULetter;

        if (widthLetter>midWidthDaletResh) {
            return ToraCharacterType.RESH;
        } else {
            return ToraCharacterType.VAV;
        }

    }
}
