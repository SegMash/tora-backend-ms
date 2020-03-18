package com.tora.backend.content.managers.core;

import com.tora.backend.content.constants.HumashParserConstants;
import com.tora.backend.content.helpers.PageCalculations;
import com.tora.backend.content.managers.api.ToraDataManager;
import com.tora.backend.content.readers.HumashMamreFileReader;
import com.tora.backend.content.readers.PagesDataReader;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.*;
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
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import static com.tora.backend.common.profiles.ImageProcessingConstants.MAX_ESTIMATE_PAGE_NUM_OF_LETTERS;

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

            //if (inputStreamMamre!=null && inputStreamJson!=null) {
            if (inputStreamMamre!=null) {
                logger.info(String.format("Getting Data Nosach: %s",nosachType.name()));
                BufferedReader bufferedReaderMamre=new BufferedReader(new InputStreamReader(inputStreamMamre));
                ToraData toraData=humashMamreFileReader.parse(bufferedReaderMamre,nosachType);
                toraDataMap.put(nosachType,toraData);
                if (inputStreamJson!=null) {
                    BufferedReader bufferedReaderJson = new BufferedReader(new InputStreamReader(inputStreamJson));
                    Map<Integer, Page> toraPagesMap = pagesDataReader.parse(bufferedReaderJson, nosachType, toraData);
                    //TODO - calculate later after paging classify
                    //pageCalculations.calculateNumOfWordsInPage(toraData, toraPagesMap);
                    toraPagesDataMap.put(nosachType,toraPagesMap);
                }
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
    public LetterPlaceResponse getLetterPlaceResponse(NosachType nosachType, PageData pageData, int letterIdxInPage) {
        ToraData toraData=this.getToraData(nosachType);
        return pageCalculations.getLetterPlaceResponse(toraData,pageData,letterIdxInPage);
    }

    @Override
    public String getSectionText(NosachType nosachType, PageData pageData, int idxStart, int idxEnd) {
        ToraData toraData=this.getToraData(nosachType);
        return pageCalculations.getSectionText(toraData,pageData,idxStart,idxEnd);
    }

    @Override
    public String getPagePrefix(NosachType nosachType, PageData pageData) {
        StringBuilder pagePrefix=new StringBuilder();
        int numOfWords=0;
        for (ToraItem toraItem : getLettersFromCursor(nosachType,pageData,null,100)) {
            numOfWords++;
            if (numOfWords==PAGE_PREFIX_WORDS) {
                break;
            }
            pagePrefix.append(toraItem.toString());
        }
        return pagePrefix.toString();
    }

    @Override
    public Page searchPage(NosachType nosachType, int psn, PageData prevPageData, List<int[]> predictedClassesList, float precision, int maxLettersPerPage) {
        if (prevPageData==null) {
            throw new RuntimeException(String.format("Previous Page %d is not paged yet!",(psn-1)));
        }
        List<ToraCharacter> toraItemList=getLettersFromCursor(nosachType,prevPageData,null, maxLettersPerPage);
        //Now find best match
        double maxResult=Integer.MIN_VALUE;
        int maxResultIndex=0;
        for (int[] arrCharType: predictedClassesList) {
            for (int i = 0; i < toraItemList.size(); i++) {
                if (toraItemList.get(i).getIndex()>0) { //Start only from first letter in each word. (page cannot start from a middle of word)
                    continue;
                }
                int match = 0;
                for (int j = 0; j < arrCharType.length; j++) {
                    if (i + j < toraItemList.size() && arrCharType[j] == toraItemList.get(i + j).getToraCharacterType().getLetterIndex()) {
                        match++;
                    }
                }
                float result = (float) match / arrCharType.length;
                if (result >= maxResult) {
                    maxResult=result;
                    maxResultIndex=i;
                }
            }
        }

        prevPageData.setNumOfLetters(countPieceOfLetters(toraItemList.subList(0,maxResultIndex)));
        LetterPlaceResponse letterPlaceResponse=pageCalculations.getLetterPlaceResponse(getToraData(nosachType),prevPageData,maxResultIndex);
        ToraData toraData=getToraData(nosachType);

        Page page=getToraPagesData(nosachType).get(psn);
        if (page==null || page.getPageData()==null) {
            page=new Page(psn,new PageData(
                letterPlaceResponse.getHumashType(),
                letterPlaceResponse.getPerekType(),
                letterPlaceResponse.getPasukType(),
                letterPlaceResponse.getWordIndexInPasuk(),
                toraData.getNumOfLines(),0));
        } else {
            page.getPageData().setHumashType(letterPlaceResponse.getHumashType());
            page.getPageData().setPerekType(letterPlaceResponse.getPerekType());
            page.getPageData().setPasukType(letterPlaceResponse.getPasukType());
            page.getPageData().setWordIndex(letterPlaceResponse.getWordIndexInPasuk());
        }
        return page;
    }

    @Override
    public PageData getFirstPageData(NosachType nosachType) {
        ToraData toraData=toraDataMap.get(nosachType);
        HumashData humashData=toraData.getHumashDataMap().values().toArray(new HumashData[] {})[0];
        HumashType humashType=humashData.getHumashType();
        Perek perek=humashData.getPerekMap().values().toArray(new Perek[]{})[0];
        PerekType perekType=perek.getPerekType();
        Pasuk pasuk=perek.getPasukMap().values().toArray(new Pasuk[]{})[0];
        PasukType pasukType=pasuk.getPasukType();
        int word=1;
        int numOfLines=toraData.getNumOfLines();
        return new PageData(humashType,perekType,pasukType,word,numOfLines,0);
    }

    //TODO - remove this function - use getLettersFromCursor
    @Override
    public List<ToraCharacter> getEstimateFirstPageLetters(NosachType nosachType) {
        //ESTIMATE_FIRST_PAGE_NUM_OF_LETTERS
        ToraData toraData=toraDataMap.get(nosachType);
        HumashData humashData=toraData.getHumashDataMap().values().toArray(new HumashData[] {})[0];
        int idx=0;
        List<ToraCharacter> toraItemList=new LinkedList<>();
        for (Perek perek : humashData.getPerekMap().values()) {
            for (Pasuk pasuk : perek.getPasukMap().values()) {
                for (Word word : pasuk.getWordMap().values()) {
                    for (ToraItem toraItem : word.getToraItemMap().values()) {
                        if (toraItem instanceof ToraCharacter) {
                            toraItemList.add((ToraCharacter)toraItem);
                            if (toraItemList.size() == MAX_ESTIMATE_PAGE_NUM_OF_LETTERS) {
                                return toraItemList;
                            }
                        }
                    }

                }
            }
        }
        return null;
    }

    @Override
    public List<ToraCharacter> getLettersFromCursor(NosachType nosachType, PageData pageData, PageData nextPageData, int maxLettersPerPage) {
        ToraData toraData=toraDataMap.get(nosachType);
        HumashData currentHumashData=toraData.getHumashDataMap().get(pageData.getHumashType());
        int idx=0;
        List<ToraCharacter> toraItemList=new LinkedList<>();
        while (currentHumashData!=null) {
            for (Perek perek : currentHumashData.getPerekMap().values()) {
                if (currentHumashData.getHumashType().equals(pageData.getHumashType()) && perek.getPerekType().getPerekNumber() < pageData.getPerekType().getPerekNumber()) {
                    continue;
                }
                for (Pasuk pasuk : perek.getPasukMap().values()) {
                    if (perek.getPerekType().getPerekNumber() == pageData.getPerekType().getPerekNumber() &&
                            pasuk.getPasukType().getPasukNumber() < pageData.getPasukType().getPasukNumber()) {
                        continue;
                    }
                    for (Word word : pasuk.getWordMap().values()) {
                        if (perek.getPerekType().getPerekNumber() == pageData.getPerekType().getPerekNumber() &&
                                pasuk.getPasukType().getPasukNumber() == pageData.getPasukType().getPasukNumber() &&
                                word.getIndex()+1<pageData.getWordIndex()) {
                            continue;
                        }
                        for (ToraItem toraItem : word.getToraItemMap().values()) {
                            if (toraItem instanceof ToraCharacter) {
                                if (nextPageData==null && toraItemList.size() == maxLettersPerPage ||
                                        nextPageData!=null && nextPageData.getHumashType()==currentHumashData.getHumashType() && nextPageData.getPerekType()==perek.getPerekType() && nextPageData.getPasukType()==pasuk.getPasukType() && word.getIndex()+1==nextPageData.getWordIndex()) {
                                    return toraItemList;
                                }
                                toraItemList.add((ToraCharacter) toraItem);
                            }
                        }

                    }
                }
            }
            currentHumashData = currentHumashData.getNextHumashData();
        }
        return toraItemList;
    }

    @Override
    public int countPieceOfLetters(List<ToraCharacter> list) {
        int numOfExpectedLetters=0;
        for (ToraCharacter toraCharacter : list) {
            numOfExpectedLetters++;
            if (toraCharacter.getToraCharacterType()==ToraCharacterType.HE || toraCharacter.getToraCharacterType()==ToraCharacterType.QOF) {
                numOfExpectedLetters++;
            }
        }
        return numOfExpectedLetters;
    }
}



