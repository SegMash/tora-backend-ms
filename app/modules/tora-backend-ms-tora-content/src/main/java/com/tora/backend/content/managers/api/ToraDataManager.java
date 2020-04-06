package com.tora.backend.content.managers.api;

import com.tora.backend.domain.model.*;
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
    LetterPlaceResponse getLetterPlaceResponse(NosachType nosachType, PageData pageData, int letterIdxInPage);
    String getSectionText(NosachType nosachType, PageData pageData, int idxStart, int idxEnd);
    String getPagePrefix(NosachType nosachType, PageData pageData);

    Page searchPage(NosachType nosachType,int psn, PageData prevPageData, List<int[]> predictedClassesList, float precision, int maxLettersPerPage);

    PageData getFirstPageData(NosachType nosachType);
    List<ToraCharacter> getEstimateFirstPageLetters(NosachType nosachType, int maxLettersPerPage);
    List<ToraCharacter> getLettersFromCursor(NosachType nosachType, PageData pageData, PageData nextPageData, int maxLettersPerPage);

    int countPieceOfLetters(List<ToraCharacter> list);
}
