package com.tora.utils;

import java.util.Arrays;

/**
 * Created by SEGEVM on 12/12/2019.
 */
public class ResearchUtilities {
    private final static String SRAK_LETTERS="זקהבהפההרהקבבהזםררגקםגוובהכהזדגגהרםקזגרההנזמזיוצצטזזשגךךםכהדזנווגזקזזקרנקזרוקונהעגוהזטןקקךקנקבהההדזו";
    private static ResearchUtilities me=new ResearchUtilities();
    public static void main(String[] args) {
        String sortedString=me.sortUniqueString(SRAK_LETTERS);
        System.out.println(sortedString);
    }

    private String sortUniqueString(String inputString) {
        char tempArray[] = inputString.toCharArray();
        Arrays.sort(tempArray);
        return new String(tempArray);
    }
}
