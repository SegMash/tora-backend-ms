package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualLamedBet extends DuelToraChar {
    public DualLamedBet(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int yAAvgLamed=mapOfMapAvgPoints.get(ToraCharacterType.LAMED).get(PointEnum.POINT_A).getY();
        int yGAvgLamed=mapOfMapAvgPoints.get(ToraCharacterType.LAMED).get(PointEnum.POINT_G).getY();
        int heightAvgLamed=yGAvgLamed-yAAvgLamed;

        int yAAvgBet=mapOfMapAvgPoints.get(ToraCharacterType.BET).get(PointEnum.POINT_A).getY();
        int yGAvgBet=mapOfMapAvgPoints.get(ToraCharacterType.BET).get(PointEnum.POINT_G).getY();
        int heightAvgBet=yGAvgBet-yAAvgBet;

        float midHeightBetLamed=(float)((heightAvgBet+heightAvgLamed))/2;

        int yALetter=letterPoints.get(PointEnum.POINT_A).getY();
        int yGLetter=letterPoints.get(PointEnum.POINT_G).getY();
        int heightLetter=yGLetter-yALetter;

        if (heightLetter>midHeightBetLamed) {
            return ToraCharacterType.LAMED;
        } else {
            return ToraCharacterType.BET;
        }
    }
}
