package com.tora.utils;

/**
 * Created by SEGEVM on 1/11/2020.
 */
public class GenerateText {
    public static void main(String[] args) {
        String textPattern="CREATE TABLE IF NOT EXISTS comparable_data_%d PARTITION OF comparable_data FOR VALUES in (%d);";
        int max=264;
        for (int i=1;i<=264;i++) {
            System.out.println(String.format(textPattern,i,i));
        }

        textPattern="CREATE TABLE IF NOT EXISTS letter_indication_%d PARTITION OF letter_indication FOR VALUES in (%d);";
        max=264;
        for (int i=1;i<=264;i++) {
            System.out.println(String.format(textPattern,i,i));
        }
    }
}
