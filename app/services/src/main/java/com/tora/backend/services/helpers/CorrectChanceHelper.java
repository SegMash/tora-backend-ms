package com.tora.backend.services.helpers;

import com.tora.backend.domain.model.enums.ResponseLetterReasonEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.response.LetterResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

/**
 * Created by SEGEVM on 11/20/2019.
 */
@Service
public class CorrectChanceHelper {
    int[][] thresholdChanceMap = new int[27][27];

    @Autowired
    public CorrectChanceHelper() {

    }

    public boolean canFilterOut(LetterResponse letterResponse) {
        return (letterResponse.getResponseLetterReasonText().equals(ResponseLetterReasonEnum.WRONG_LETTER.toString()) &&
                letterResponse.getCorrectChance()*100>thresholdChanceMap[letterResponse.getTrained().getLetterIndex()][letterResponse.getClassified().getLetterIndex()]);
    }

    @PostConstruct
    private void init() {
        for (int shouldBe=0;shouldBe<27;shouldBe++) {
            for (int identify=0;identify<27;identify++) {
                thresholdChanceMap[shouldBe][identify]=1;
            }
        }
        thresholdChanceMap[ToraCharacterType.ALEF.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=5;
        thresholdChanceMap[ToraCharacterType.ALEF.getLetterIndex()][ToraCharacterType.YOD.getLetterIndex()]=4;
        thresholdChanceMap[ToraCharacterType.ALEF.getLetterIndex()][ToraCharacterType.LAMED.getLetterIndex()]=7;

        thresholdChanceMap[ToraCharacterType.GIMEL.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.GIMEL.getLetterIndex()][ToraCharacterType.VAV.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.GIMEL.getLetterIndex()][ToraCharacterType.TZADI.getLetterIndex()]=5;

        thresholdChanceMap[ToraCharacterType.DALET.getLetterIndex()][ToraCharacterType.VAV.getLetterIndex()]=4;
        thresholdChanceMap[ToraCharacterType.DALET.getLetterIndex()][ToraCharacterType.RESH.getLetterIndex()]=4;

        thresholdChanceMap[ToraCharacterType.HE.getLetterIndex()][ToraCharacterType.HET.getLetterIndex()]=6;

        thresholdChanceMap[ToraCharacterType.VAV.getLetterIndex()][ToraCharacterType.DALET.getLetterIndex()]=6;
        thresholdChanceMap[ToraCharacterType.VAV.getLetterIndex()][ToraCharacterType.FINAL_KAF.getLetterIndex()]=3;

        //thresholdChanceMap[ToraCharacterType.ZAYIN.getLetterIndex()][ToraCharacterType.YOD.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.ZAYIN.getLetterIndex()][ToraCharacterType.RESH.getLetterIndex()]=3;
        thresholdChanceMap[ToraCharacterType.ZAYIN.getLetterIndex()][ToraCharacterType.DALET.getLetterIndex()]=10;

        thresholdChanceMap[ToraCharacterType.TET.getLetterIndex()][ToraCharacterType.LAMED.getLetterIndex()]=3;
        thresholdChanceMap[ToraCharacterType.TET.getLetterIndex()][ToraCharacterType.MEM.getLetterIndex()]=5;
        thresholdChanceMap[ToraCharacterType.TET.getLetterIndex()][ToraCharacterType.FINAL_TZADI.getLetterIndex()]=8;

        thresholdChanceMap[ToraCharacterType.YOD.getLetterIndex()][ToraCharacterType.RESH.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.FINAL_KAF.getLetterIndex()][ToraCharacterType.RESH.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.FINAL_MEM.getLetterIndex()][ToraCharacterType.NUN.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.NUN.getLetterIndex()][ToraCharacterType.BET.getLetterIndex()]=3;
        thresholdChanceMap[ToraCharacterType.NUN.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.NUN.getLetterIndex()][ToraCharacterType.LAMED.getLetterIndex()]=9;
        thresholdChanceMap[ToraCharacterType.NUN.getLetterIndex()][ToraCharacterType.TZADI.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.FINAL_NUN.getLetterIndex()][ToraCharacterType.GIMEL.getLetterIndex()]=8;
        thresholdChanceMap[ToraCharacterType.FINAL_NUN.getLetterIndex()][ToraCharacterType.VAV.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.FINAL_NUN.getLetterIndex()][ToraCharacterType.YOD.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.FINAL_NUN.getLetterIndex()][ToraCharacterType.TAV.getLetterIndex()]=1;

        thresholdChanceMap[ToraCharacterType.SAMEKH.getLetterIndex()][ToraCharacterType.TET.getLetterIndex()]=4;
        thresholdChanceMap[ToraCharacterType.SAMEKH.getLetterIndex()][ToraCharacterType.SHIN.getLetterIndex()]=3;

        thresholdChanceMap[ToraCharacterType.AYIN.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=8;
        thresholdChanceMap[ToraCharacterType.AYIN.getLetterIndex()][ToraCharacterType.SHIN.getLetterIndex()]=3;
        thresholdChanceMap[ToraCharacterType.AYIN.getLetterIndex()][ToraCharacterType.TAV.getLetterIndex()]=6;

        thresholdChanceMap[ToraCharacterType.PE.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=4;
        thresholdChanceMap[ToraCharacterType.PE.getLetterIndex()][ToraCharacterType.NUN.getLetterIndex()]=1;

        thresholdChanceMap[ToraCharacterType.FINAL_PE.getLetterIndex()][ToraCharacterType.RESH.getLetterIndex()]=5;

        thresholdChanceMap[ToraCharacterType.TZADI.getLetterIndex()][ToraCharacterType.DALET.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.FINAL_TZADI.getLetterIndex()][ToraCharacterType.ZAYIN.getLetterIndex()]=8;
        thresholdChanceMap[ToraCharacterType.FINAL_TZADI.getLetterIndex()][ToraCharacterType.FINAL_KAF.getLetterIndex()]=1;
        thresholdChanceMap[ToraCharacterType.FINAL_TZADI.getLetterIndex()][ToraCharacterType.AYIN.getLetterIndex()]=1;

        thresholdChanceMap[ToraCharacterType.RESH.getLetterIndex()][ToraCharacterType.DALET.getLetterIndex()]=6;
        thresholdChanceMap[ToraCharacterType.RESH.getLetterIndex()][ToraCharacterType.YOD.getLetterIndex()]=2;

        thresholdChanceMap[ToraCharacterType.SHIN.getLetterIndex()][ToraCharacterType.HE.getLetterIndex()]=2;
        thresholdChanceMap[ToraCharacterType.SHIN.getLetterIndex()][ToraCharacterType.VAV.getLetterIndex()]=6;

        thresholdChanceMap[ToraCharacterType.TAV.getLetterIndex()][ToraCharacterType.PE.getLetterIndex()]=5;

    }

}
