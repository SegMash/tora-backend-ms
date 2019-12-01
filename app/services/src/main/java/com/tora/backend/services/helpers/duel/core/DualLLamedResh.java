package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualLLamedResh extends DuelToraChar {
    public DualLLamedResh(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int yBAvgLamed=mapOfMapAvgPoints.get(ToraCharacterType.LAMED).get(PointEnum.POINT_B).getY();
        int yFAvgLamed=mapOfMapAvgPoints.get(ToraCharacterType.LAMED).get(PointEnum.POINT_F).getY();
        int heightAvgLamed=yFAvgLamed-yBAvgLamed;

        int yBAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_B).getY();
        int yFAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_F).getY();
        int heightAvgResh=yFAvgResh-yBAvgResh;

        float midHeightReshLamed=(float)((heightAvgLamed+heightAvgResh))/2;

        int yBLetter=letterPoints.get(PointEnum.POINT_B).getY();
        int yFLetter=letterPoints.get(PointEnum.POINT_F).getY();
        int heightLetter=yFLetter-yBLetter;

        if (heightLetter>midHeightReshLamed) {
            return ToraCharacterType.LAMED;
        } else {
            return ToraCharacterType.RESH;
        }



    }
}
