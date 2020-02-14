package com.tora.backend.content.helpers;

import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.SpaceType;
import com.tora.backend.domain.response.LetterPlaceResponse;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/7/2019.
 */
@Component
public class PageCalculations {
    public void calculateNumOfWordsInPage(ToraData toraData, Map<Integer,Page> toraPagesMap) {
        Page currentPage=toraPagesMap.get(1);
        Page nextPage=toraPagesMap.get(currentPage.getPageIndex()+1);
        int wordsCounter=0;
        int lettersCounter=0;
        for (HumashData humashData : toraData.getHumashDataMap().values()) {
            for (Perek perek : humashData.getPerekMap().values()) {
                for (Pasuk pasuk : perek.getPasukMap().values()) {
                    int countLettersInWholePasuk=countLetters(pasuk.getWordMap().values());
                    int cutWordsFromPrevPage=0;
                    if (nextPage!=null) {
                        if ((nextPage.getPageData().getHumashType().equals(humashData.getHumashType()))
                            && (nextPage.getPageData().getPerekType().equals(perek.getPerekType()))
                            && (nextPage.getPageData().getPasukType().equals(pasuk.getPasukType()))) {
                            wordsCounter+=nextPage.getPageData().getWordIndex()-1;
                            int lettersOfNextPage=0;
                            for (Word word : pasuk.getWordMap().values()) {
                                if (word.getIndex()>=nextPage.getPageData().getWordIndex()-1) {
                                    lettersOfNextPage+=word.getCountLetters();
                                } else {
                                    currentPage.addPageItems(word.getToraItemMap().values());
                                    currentPage.addPageItem(new ToraSpace(0, SpaceType.REGULAR));
                                    cutWordsFromPrevPage++;
                                }
                            }
                            lettersCounter+=(countLettersInWholePasuk-lettersOfNextPage);
                            currentPage.setNumOfWords(wordsCounter);
                            currentPage.setNumOfLetters(lettersCounter);
                            currentPage=nextPage;
                            wordsCounter=1-nextPage.getPageData().getWordIndex();
                            lettersCounter=lettersOfNextPage-countLettersInWholePasuk;
                            nextPage=toraPagesMap.get(currentPage.getPageIndex()+1);
                        }
                    }
                    wordsCounter+=pasuk.getRealWords();
                    lettersCounter+=countLetters(pasuk.getWordMap().values());
                    for (Word word : pasuk.getWordMap().values()) {
                        if (cutWordsFromPrevPage>0) {
                            cutWordsFromPrevPage--;
                            continue;
                        }
                        currentPage.addPageItems(word.getToraItemMap().values());
                        currentPage.addPageItem(new ToraSpace(0, SpaceType.REGULAR));
                    }
                    //System.out.println(pasuk.toString().trim());
                    //System.out.println(countLettersInWholePasuk+"\t"+pasuk.toString().trim());

                }
            }
        }
        currentPage.setNumOfWords(wordsCounter);
        currentPage.setNumOfLetters(lettersCounter);
    }


    public LetterPlaceResponse getLetterPlaceResponse(ToraData toraData,PageData pageData, int letterIdxInPage) {

        LetterPlaceResponse letterPlaceResponse;
        HumashData currentHumash=toraData.getHumashData(pageData.getHumashType());
        Perek perek=currentHumash.getPerek(pageData.getPerekType());
        Pasuk pasuk=perek.getPasuk(pageData.getPasukType());
        int startPageWordIndex=pageData.getWordIndex();
        String lineText="";



        int letterIdx=0;
        boolean startCounting=false;

        while (currentHumash!=null) {
            for (Perek prk : currentHumash.getPerekMap().values()) {
                for (Pasuk psk : prk.getPasukMap().values()) {
                    if (prk.getPerekType().equals(perek.getPerekType()) &&
                            psk.getPasukType().equals(pasuk.getPasukType())) {
                        startCounting = true;
                    }
                    int pasukLetterCount = 0;
                    if (startCounting) {
                        if (letterIdx == 0) {
                            List<Word> list = new ArrayList<>(psk.getWordMap().values());
                            pasukLetterCount = countLetters(list.subList(startPageWordIndex - 1, list.size()));
                        } else {
                            pasukLetterCount = countLetters(psk.getWordMap().values());
                        }
                    }
                    if (letterIdx + pasukLetterCount > letterIdxInPage) {// && (letterIdx+pasukLetterCount>=indexStartLine) && (letterIdx+pasukLetterCount<=indexEndLine || indexEndLine<0)) {
                        int letterInPasukIndex = letterIdxInPage - letterIdx + 1;
                        //calculate indexInLastWord
                        int indexInLastWord = 0;
                        int wordIndexInPasuk=0;
                        for (Word word : psk.getWordMap().values()) {
                            wordIndexInPasuk=word.getIndex()+1;
                            if (indexInLastWord + word.getCountLetters() > letterInPasukIndex) {
                                indexInLastWord = letterInPasukIndex - indexInLastWord;
                                break;
                            } else {
                                indexInLastWord += word.getCountLetters();
                            }
                        }
                        letterPlaceResponse = new LetterPlaceResponse(
                                letterIdxInPage,
                                letterInPasukIndex,
                                indexInLastWord,
                                currentHumash.getHumashType(),
                                prk.getPerekType(),
                                psk.getPasukType(),
                                letterIdx == 0 ? psk.getSubString(startPageWordIndex) : psk.toString());
                        letterPlaceResponse.setWordIndexInPasuk(wordIndexInPasuk);
                        return letterPlaceResponse;
                    } else {
                        letterIdx += pasukLetterCount;
                    }
                }
            }
            currentHumash=currentHumash.getNextHumashData();
        }
        return null;
    }


    public String getSectionText(ToraData toraData,PageData pageData, int idxStart, int idxEnd) {

        LetterPlaceResponse letterPlaceResponse;
        HumashData humashData=toraData.getHumashData(pageData.getHumashType());
        Perek perek=humashData.getPerek(pageData.getPerekType());
        Pasuk pasuk=perek.getPasuk(pageData.getPasukType());
        int startPageWordIndex=pageData.getWordIndex();
        String lineText="";
        /*HumashData nextHumashData=toraData.getHumashData(nextPageData.getHumashType());
        Perek nextPerek=nextHumashData.getPerek(nextPageData.getPerekType());
        Pasuk nextPasuk=nextPerek.getPasuk(nextPageData.getPasukType());
        int nextStartPageWordIndex=nextPageData.getWordIndex();*/

        int letterIdx=0;
        boolean startCounting=false;
        boolean inLine=false;
        StringBuilder sectionText=new StringBuilder();
        for (Perek prk : humashData.getPerekMap().values()) {
            for (Pasuk psk : prk.getPasukMap().values()) {
                if (prk.getPerekType().equals(perek.getPerekType()) &&
                        psk.getPasukType().equals(pasuk.getPasukType())) {
                    startCounting=true;
                }
                int pasukLetterCount=0;
                String pasukInPage=psk.toString();
                if (startCounting) {
                    if (letterIdx==0) {
                        List<Word> list=new ArrayList<>(psk.getWordMap().values());
                        List<Word> subList=list.subList(startPageWordIndex-1,list.size());
                        pasukLetterCount=countLetters(subList);
                        pasukInPage=getPasukInPage(subList);
                    } else {
                        pasukLetterCount=countLetters(psk.getWordMap().values());
                    }
                }
                if (inLine && letterIdx>idxEnd) {
                    return getSubStringNoSpacesPrefix(sectionText.toString(),(idxEnd-idxStart));
                }
                if (!inLine && letterIdx+pasukLetterCount>idxStart) {
                    int diff=idxStart-letterIdx+1;
                    sectionText=sectionText.append(getSubStringNoSpacesSuffix(pasukInPage,diff));
                    inLine=true;
                } else if (inLine) {
                    sectionText=sectionText.append(' ').append(psk.toString());
                }
                letterIdx+=pasukLetterCount;
            }
        }
        if (sectionText.length()>0) {
            return getSubStringNoSpacesPrefix(sectionText.toString(),(idxEnd-idxStart));
        }
        return null;
    }


    private int countLetters(Collection<Word> words) {
        int countLetters=0;
        for (Word word : words) {
            countLetters+=word.getCountLetters();
        }
        return countLetters;
    }

    private String getPasukInPage(Collection<Word> words) {
        StringBuilder pasukInPageBuilder = new StringBuilder();
        for (Word word : words) {
            pasukInPageBuilder.append(word).append(" ");
        }
        return pasukInPageBuilder.toString().trim();
    }

    private String getSubStringNoSpacesSuffix(String orig,int index) {
        int indexWithSpaces=0;
        int i=0;
        while (i<orig.length() && indexWithSpaces<index) {
            if (orig.charAt(i++)!=' ') {
                indexWithSpaces++;
            }
        }
        return orig.substring(i-1);
    }
    private String getSubStringNoSpacesPrefix(String orig,int index) {
        int indexWithSpaces=0;
        int i=0;
        while (i<orig.length() && indexWithSpaces<index) {
            if (orig.charAt(i++)!=' ') {
                indexWithSpaces++;
            }
        }
        return orig.substring(0,i+1);
    }

}
