package com.tora.backend.services.tests;

import com.tora.backend.domain.model.ComparableImageData;
import org.testng.annotations.Test;

import java.io.*;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 8/8/2019.
 */

public class LettersFetch {
    private final static String DB_FILES_PATH="../../SaveWorkDir";
    @Test
    public List<ComparableImageData> getLetters() {
        int letterIdx=1;
        int count=100;
        int letterCounter=0;
        String pagePath=String.format("%s/%s",DB_FILES_PATH,getTenant());
        File path=new File(pagePath);
        List<ComparableImageData> lettersList=new LinkedList<>();
        for (File file : path.listFiles()) {
            if (file.getName().startsWith("classify_")) {
                System.out.println(file.getName());
                List<ComparableImageData> comparableImageDataList = null;
                try {
                    ObjectInputStream readObject = new ObjectInputStream(new FileInputStream(file));
                    comparableImageDataList = (List<ComparableImageData>) readObject.readObject();
                    readObject.close();
                } catch (FileNotFoundException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (ClassNotFoundException e) {
                    e.printStackTrace();
                }

                for (ComparableImageData comparableImageData : comparableImageDataList) {
                    if (comparableImageData.getRepresentCharacter().getLetterIndex()==letterIdx) {
                        lettersList.add(comparableImageData);
                        letterCounter++;
                        if (letterCounter==count) {
                            return lettersList;
                        }
                    }
                }
            }

        }
        return lettersList;
    }


    private String getTenant() {
        return "segev3";
    }
}
