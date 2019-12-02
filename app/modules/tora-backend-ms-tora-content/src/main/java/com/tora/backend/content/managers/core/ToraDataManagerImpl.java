package com.tora.backend.content.managers.core;

import com.tora.backend.content.constants.HumashParserConstants;
import com.tora.backend.content.helpers.PageCalculations;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.content.readers.HumashMamreFileReader;
import com.tora.backend.content.readers.PagesDataReader;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.LetterPlaceResponse;
import com.tora.backend.domain.response.LetterResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/16/2019.
 */
@Service
public class ToraDataManagerImpl implements ToraDataManager {

    Map<NosachType, ToraData> toraDataMap;
    Map<NosachType, Map<Integer,Page>> toraPagesDataMap;

    Logger logger= LoggerFactory.getLogger(this.getClass());

    private final HumashMamreFileReader humashMamreFileReader;
    private final PagesDataReader pagesDataReader;
    private final PageCalculations pageCalculations;
    private final UserProfileHolder userProfileHolder;

    private final int PAGE_PREFIX_WORDS=6;

    @Autowired
    public ToraDataManagerImpl(HumashMamreFileReader humashMamreFileReader,
                               PagesDataReader pagesDataReader,
                               PageCalculations pageCalculations,
                               final UserProfileHolder userProfileHolder) {
        this.humashMamreFileReader=humashMamreFileReader;
        this.pagesDataReader=pagesDataReader;
        this.pageCalculations=pageCalculations;
        this.userProfileHolder=userProfileHolder;
        toraDataMap = new HashMap<>();
        toraPagesDataMap = new HashMap<>();
    }

    public void init() {
        initData();
    }

    @PostConstruct
    private void initData() {
        for (NosachType nosachType : NosachType.values()) {
            String mamreFilePath= HumashParserConstants.MAMRE_BASED_PATH+"/"+nosachType.name()+".txt";
            String jsonFilePath= HumashParserConstants.MAMRE_BASED_PATH+"/"+nosachType.name()+".json";
            InputStream inputStreamMamre=this.getClass().getResourceAsStream(mamreFilePath);
            InputStream inputStreamJson=this.getClass().getResourceAsStream(jsonFilePath);

            if (inputStreamMamre!=null && inputStreamJson!=null) {
                logger.info(String.format("Getting Data Nosach: %s",nosachType.name()));
                BufferedReader bufferedReaderMamre=new BufferedReader(new InputStreamReader(inputStreamMamre));
                BufferedReader bufferedReaderJson=new BufferedReader(new InputStreamReader(inputStreamJson));
                ToraData toraData=humashMamreFileReader.parse(bufferedReaderMamre,nosachType);
                Map<Integer,Page> toraPagesMap=pagesDataReader.parse(bufferedReaderJson,nosachType,toraData);
                pageCalculations.calculateNumOfWordsInPage(toraData,toraPagesMap);
                toraDataMap.put(nosachType,toraData);
                toraPagesDataMap.put(nosachType,toraPagesMap);
            } else {
                logger.warn(String.format("Missing Data File Of Nosach: %s",nosachType.name()));
            }
        }
    }



    @Override
    public ToraData getToraData(NosachType nosachType) {

        return toraDataMap.get(nosachType);
    }

    @Override
    public Map<Integer,Page> getToraPagesData(NosachType nosachType) {
        return toraPagesDataMap.get(nosachType);
    }

    @Override
    public void printResults(List<LetterResponse> letterResponses) {
        if (letterResponses==null) {
            return;
        }
        for (LetterResponse letterResponse : letterResponses) {
            int letterIdx=letterResponse.getLetterPlaceResponse().getLetterIdxInPage();
            int psn=letterResponse.getPsn();
            Page page=toraPagesDataMap.get(userProfileHolder.getUserProfile().getNosachType()).get(psn);
            StringBuilder sb=new StringBuilder();
            for (int idx=letterIdx-20;idx<letterIdx+20;idx++) {
                if (idx>-1 && idx<page.getPageItemListNoSpaces().size()) {
                    ToraItem toraItem = page.getPageItemListNoSpaces().get(idx);
                    if (idx+1 != letterIdx) {
                        sb.append("\u001B[30m" + toraItem);
                    } else {
                        sb.append("\u001B[31m" + letterResponse.getClassified() + "\u001B[30m(" + toraItem + ")");
                    }
                }
            }
            System.out.println(sb.toString());
        }
    }

    @Override
    public LetterPlaceResponse getLetterPlaceResponse(NosachType nosachType, int psn, int letterIdxInPage) {
        ToraData toraData=this.getToraData(nosachType);
        PageData pageData=this.getToraPagesData(nosachType).get(psn).getPageData();
        return pageCalculations.getLetterPlaceResponse(toraData,pageData,letterIdxInPage);
    }

    @Override
    public String getSectionText(NosachType nosachType, int psn, int idxStart, int idxEnd) {
        ToraData toraData=this.getToraData(nosachType);
        PageData pageData=this.getToraPagesData(nosachType).get(psn).getPageData();
        return pageCalculations.getSectionText(toraData,pageData,idxStart,idxEnd);
    }

    @Override
    public String getPagePrefix(NosachType nosachType, int psn) {
        ToraData toraData=this.getToraData(nosachType);
        Page page=this.getToraPagesData(nosachType).get(psn);
        StringBuilder pagePrefix=new StringBuilder();
        int numOfWords=0;
        ToraItem prevItem=null;
        for (ToraItem toraItem : page.getPageItemList()) {
            if (toraItem instanceof ToraSpace && !(prevItem instanceof ToraSpace)) {
                numOfWords++;
                if (numOfWords==PAGE_PREFIX_WORDS) {
                    break;
                }
            }
            pagePrefix.append(toraItem.toString());
            prevItem=toraItem;
        }
        return pagePrefix.toString();
    }
}
