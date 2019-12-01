package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualNunKaf extends DuelToraChar {
    public DualNunKaf(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int xLUAvgNun=mapOfMapAvgPoints.get(ToraCharacterType.NUN).get(PointEnum.POINT_LU).getX();
        int xLDAvgNun=mapOfMapAvgPoints.get(ToraCharacterType.NUN).get(PointEnum.POINT_LD).getX();
        int widthAvgNun=xLUAvgNun-xLDAvgNun;

        int xLUAvgKaf=mapOfMapAvgPoints.get(ToraCharacterType.KAF).get(PointEnum.POINT_LU).getX();
        int xLDAvgKaf=mapOfMapAvgPoints.get(ToraCharacterType.KAF).get(PointEnum.POINT_LD).getX();
        int widthAvgKaf=xLUAvgKaf-xLDAvgKaf;

        float midWidthNunKaf=(float)((widthAvgNun+widthAvgKaf))/2;

        int xLULetter=letterPoints.get(PointEnum.POINT_LU).getX();
        int xLDLetter=letterPoints.get(PointEnum.POINT_LD).getX();
        int widthLetter=xLULetter-xLDLetter;

        if (widthLetter<midWidthNunKaf) {
            return ToraCharacterType.KAF;
        } else {
            return ToraCharacterType.NUN;
        }



    }
}
