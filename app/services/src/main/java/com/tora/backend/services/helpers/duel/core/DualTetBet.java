package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualTetBet extends DuelToraChar {
    public DualTetBet(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        int xRAvgTet=mapOfMapAvgPoints.get(ToraCharacterType.TET).get(PointEnum.POINT_R).getX();
        int xLAvgTet=mapOfMapAvgPoints.get(ToraCharacterType.TET).get(PointEnum.POINT_L).getX();
        int widthAvgTet=xRAvgTet-xLAvgTet;

        int xRAvgBet=mapOfMapAvgPoints.get(ToraCharacterType.BET).get(PointEnum.POINT_R).getX();
        int xLAvgBet=mapOfMapAvgPoints.get(ToraCharacterType.BET).get(PointEnum.POINT_L).getX();
        int widthAvgBet=xRAvgBet-xLAvgBet;

        float midWidthBetTet=(float)((widthAvgTet+widthAvgBet))/2;

        int xRLetter=letterPoints.get(PointEnum.POINT_R).getX();
        int xLLetter=letterPoints.get(PointEnum.POINT_L).getX();
        int widthLetter=xRLetter-xLLetter;

        if (widthLetter>midWidthBetTet) {
            return ToraCharacterType.TET;
        } else {
            return ToraCharacterType.BET;
        }

    }
}
