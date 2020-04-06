package com.tora.backend.content.readers;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.content.constants.HumashParserConstants;
import com.tora.backend.domain.model.*;
import com.tora.backend.domain.model.enums.*;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;

/**
 * Created by SEGEVM on 7/3/2019.
 */
@Component
public class HumashMamreFileReader {
    public ToraData parse(BufferedReader reader, NosachType nosachType) {
        ToraData toraData=new ToraData(nosachType);
        HumashData currentHumash=null;
        Perek currentPerek;
        try {
            while (reader.ready()) {
                String line = reader.readLine();
                if (CommonMethods.isEmpty(line)) {
                    continue;
                }
                if (line.matches("<H>.*</H>")) {
                    String currentBook = line.replaceFirst("<H>(.*)</H>", "$1");
                    HumashData newHumash = new HumashData(HumashType.forHebrewName(currentBook));
                    if (currentHumash!=null) {
                        currentHumash.setNextHumashData(newHumash);
                    }
                    currentHumash=newHumash;
                    toraData.addHumashData(currentHumash);
                } else {
                    if (line.matches("<B>.*</B>.*")) {
                        String perekIdx = line.replaceFirst("<B>(.*),(.*)</B>(.*)", "$1");
                        String pasukIdx = line.replaceFirst("<B>(.*),(.*)</B>(.*)", "$2");
                        if (currentHumash == null) {
                            throw new RuntimeException("No Humash Detected Before line " + line);
                        }
                        PerekType perekType = PerekType.forHebrewName(perekIdx);
                        currentPerek = currentHumash.getPerek(perekType);
                        if (null == currentPerek) {
                            currentPerek = new Perek(perekType);
                            currentHumash.addPerek(currentPerek);
                        }
                        PasukType pasukType = PasukType.forHebrewName(pasukIdx);
                        Pasuk cuurentPasuk = new Pasuk(pasukType);
                        currentPerek.addPasuk(cuurentPasuk);

                        String restLine = line.replaceFirst("<B>(.*),(.*)</B>(.*)", "$3");
                        //Fix for "KRI & KTIV"
                        if (restLine.matches(".*[(].*[)].*")) {
                            restLine = restLine.replaceAll("(.*) (.*?)[(](.*)[)](.*)", "$1$2$4");
                            //System.out.println(restLine);
                        }
                        //System.out.println(restLine);
                        String[] words = restLine.split(HumashParserConstants.SPACE);
                        int workIdx = 0;
                        for (String wordStr : words) {
                            if (CommonMethods.isEmpty(wordStr)) {
                                continue;
                            }
                            Word word = new Word(workIdx);
                            if (wordStr.equals("s")) {
                                ToraItem toraSpace = new ToraSpace(0, SpaceType.SGURA);
                                word.addToraItem(toraSpace);

                            } else if (wordStr.equals("p")) {
                                ToraItem toraSpace = new ToraSpace(0, SpaceType.PTUCHA);
                                word.addToraItem(toraSpace);
                            } else {
                                wordStr = wordStr.replaceAll("(.*)<" + HumashParserConstants.SMALL_SIGN + ">(.*)</" + HumashParserConstants.SMALL_SIGN + ">(.*)", "$1S$2$3");
                                wordStr = wordStr.replaceAll("(.*)<" + HumashParserConstants.BIG_SIGN + ">(.*)</" + HumashParserConstants.BIG_SIGN + ">(.*)", "$1B$2$3");
                                int charIndex = 0;

                                for (int i = 0; i < wordStr.length(); i++) {
                                    boolean isBig = false;
                                    boolean isSmall = false;
                                    if (wordStr.charAt(i) == 'S') {
                                        i++;
                                        isSmall = true;
                                    }
                                    if (wordStr.charAt(i) == 'B') {
                                        i++;
                                        isBig = true;
                                    }
                                    if (wordStr.charAt(i) == 'p') {
                                        ToraItem toraSpace = new ToraSpace(charIndex, SpaceType.PTUCHA);
                                        word.addToraItem(toraSpace);
                                    } else {
                                        ToraCharacterType toraCharacterType = ToraCharacterType.forHebrewName(wordStr.charAt(i));
                                        ToraItem toraCharacter = new ToraCharacter(charIndex, toraCharacterType,isSmall,isBig);
                                        word.addToraItem(toraCharacter);
                                    }
                                    charIndex++;
                                }
                            }
                            cuurentPasuk.addWord(word);
                            workIdx++;
                        }
                    } else {
                        throw new RuntimeException("Illegal line in file:" + line);
                    }
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        return toraData;
    }
}
