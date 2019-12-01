package com.tora.backend.services.helpers.duel.api;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public abstract class DuelToraChar {
    final protected Map<PointEnum,Point> letterPoints;

    public DuelToraChar(final Map<PointEnum, Point> letterPoints) {
        this.letterPoints = letterPoints;
    }
    abstract public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints);
}
