package com.tora.backend.image.processing;

import java.util.Arrays;
import java.util.SortedMap;

/**
 * Created by SEGEVM on 7/4/2019.
 */
public class CommonMethods {
    private final static int HISTOGRAM_FACTOR=3;
    private final static int MAX_SPACE_BETWEEN_WORD_FACTOR=20; //the value should be image.width/26
    private final static int MIN_SPACE_BETWEEN_WORD_FACTOR=100; //the value should be image.width/100



    public static int[] buildHistogram(int[] arr) {
        //Assume all values are positive!!!
        int max=Integer.MIN_VALUE;
        for (int x : arr) {
            if (max<x) {
                max=x;
            }
        }
        int[] histogram=new int[max/HISTOGRAM_FACTOR+1];
        for (int x : arr) {
            histogram[x/HISTOGRAM_FACTOR]++;
        }
        return histogram;
    }

    public static int findMaxJump(Integer[] arr) {
        int maxJump=Integer.MIN_VALUE;
        int valueAtmaxJump=0;
        if (arr==null || arr.length==0) {
            return 0;
        }
        if (arr.length<2) {
            return arr[0];
        }
        for (int i=1;i<arr.length;i++) {
            if (maxJump<(arr[i]-arr[i-1])) {
                maxJump=arr[i]-arr[i-1];
                valueAtmaxJump=arr[i];
            }
        }
        return valueAtmaxJump;
    }


    public static int findIndexOfMinWordSpace(SortedMap<Integer,Integer> map, int expectedNumOfWordsInPage, int numOfLines, int imageWidth) {
        Integer[] arrKeys=map.keySet().toArray(new Integer[map.size()]);
        int i=arrKeys.length-1;
        /*while (arrKeys[i]>imageWidth/MAX_SPACE_BETWEEN_WORD_FACTOR) {
            i--;
        }*/
        int sumWords=numOfLines;
        int lastInc=0;
        while (sumWords<expectedNumOfWordsInPage && i>0) { // && arrKeys[i]>=imageWidth/MIN_SPACE_BETWEEN_WORD_FACTOR) {
            lastInc=map.get(arrKeys[i]);
            sumWords+=lastInc;
            i--;
        }
        if (sumWords>expectedNumOfWordsInPage) {
            if ((sumWords-expectedNumOfWordsInPage)>(expectedNumOfWordsInPage-(sumWords-lastInc))) {
                i++;
            }
        }
        //System.out.println(String.format("Count %d words. Should be %d words",sumWords,expectedNumOfWordsInPage));
        return arrKeys[i+1];
    }


    public static int findIndexOfSecondMax(SortedMap<Integer,Integer> map) {
        Integer[] arrKeys=map.keySet().toArray(new Integer[map.size()]);
        for (int k : map.keySet()) {
            System.out.println(String.format("Key: %d\tValue: %d",k,map.get(k)));
        }
        int i=0;
        while (map.get(arrKeys[i])<map.get(arrKeys[i+1]) && i<arrKeys.length+1) {
            i++;
        }
        while (map.get(arrKeys[i])>=map.get(arrKeys[i+1]) && i<arrKeys.length+1) {
            i++;
        }
        Integer[] arrValues=map.values().toArray(new Integer[map.size()]);
        Integer [] newArrKeys=Arrays.copyOfRange(arrValues,i,arrKeys.length-i);
        int secondMax=findMaxJump(newArrKeys);
        while (map.get(arrKeys[i])!=secondMax && i<arrKeys.length+1) {
            i++;
        }
        return i;
    }
}
