package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualReshFinalKaf extends DuelToraChar {
    public DualReshFinalKaf(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int yCAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_B).getY();
        int yEAvgResh=mapOfMapAvgPoints.get(ToraCharacterType.RESH).get(PointEnum.POINT_F).getY();
        int heightAvgResh=yEAvgResh-yCAvgResh;

        int yCAvgFKaf=mapOfMapAvgPoints.get(ToraCharacterType.FINAL_KAF).get(PointEnum.POINT_B).getY();
        int yEAvgFKaf=mapOfMapAvgPoints.get(ToraCharacterType.FINAL_KAF).get(PointEnum.POINT_F).getY();
        int heightAvgFKaf=yEAvgFKaf-yCAvgFKaf;

        float midHeightReshFKaf=(float)((heightAvgResh+heightAvgFKaf))/2;

        int yCLetter=letterPoints.get(PointEnum.POINT_B).getY();
        int yELetter=letterPoints.get(PointEnum.POINT_F).getY();
        int heightLetter=yELetter-yCLetter;

        if (heightLetter>midHeightReshFKaf) {
            return ToraCharacterType.FINAL_KAF;
        } else {
            return ToraCharacterType.RESH;
        }



    }
}
