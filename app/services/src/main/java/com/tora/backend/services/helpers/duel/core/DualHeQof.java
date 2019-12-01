package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualHeQof extends DuelToraChar {
    public DualHeQof(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int yBAvgQof=mapOfMapAvgPoints.get(ToraCharacterType.QOF).get(PointEnum.POINT_B).getY();
        int yFAvgQof=mapOfMapAvgPoints.get(ToraCharacterType.QOF).get(PointEnum.POINT_F).getY();
        int heightAvgQof=yFAvgQof-yBAvgQof;

        int yBAvgHe=mapOfMapAvgPoints.get(ToraCharacterType.HE).get(PointEnum.POINT_B).getY();
        int yFAvgHe=mapOfMapAvgPoints.get(ToraCharacterType.HE).get(PointEnum.POINT_F).getY();
        int heightAvgHe=yFAvgHe-yBAvgHe;

        float midHeightQofHe=(float)((heightAvgHe+heightAvgQof))/2;

        int yBLetter=letterPoints.get(PointEnum.POINT_B).getY();
        int yFLetter=letterPoints.get(PointEnum.POINT_F).getY();
        int heightLetter=yFLetter-yBLetter;

        if (heightLetter>midHeightQofHe) {
            return ToraCharacterType.QOF;
        } else {
            return ToraCharacterType.HE;
        }



    }
}
