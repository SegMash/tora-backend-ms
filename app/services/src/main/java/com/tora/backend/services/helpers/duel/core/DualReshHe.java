package com.tora.backend.services.helpers.duel.core;

import com.tora.backend.domain.model.Point;
import com.tora.backend.domain.model.enums.PointEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.services.helpers.duel.api.DuelToraChar;

import java.util.Map;

/**
 * Created by SEGEVM on 10/13/2019.
 */
public class DualReshHe extends DuelToraChar {
    public DualReshHe(Map<PointEnum, Point> letterPoints) {
        super(letterPoints);
    }

    @Override
    public ToraCharacterType solve(Map<ToraCharacterType, Map<PointEnum, Point>> mapOfMapAvgPoints) {
        return null;
    }
}
