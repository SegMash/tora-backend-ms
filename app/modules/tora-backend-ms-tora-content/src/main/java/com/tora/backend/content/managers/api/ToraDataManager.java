package com.tora.backend.content.managers.api;

import com.tora.backend.domain.model.Page;
import com.tora.backend.domain.model.ToraData;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;

import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/16/2019.
 */
public interface ToraDataManager {
    ToraData getToraData(NosachType nosachType);
    Map<Integer,Page> getToraPagesData(NosachType nosachType);
    void printResults(List<LetterResponse> letterResponses);
    LetterPlaceResponse getLetterPlaceResponse(NosachType nosachType, int psn, int letterIdxInPage);
    String getSectionText(NosachType nosachType, int psn, int idxStart, int idxEnd);
    String getPagePrefix(NosachType nosachType, int psn);
}
