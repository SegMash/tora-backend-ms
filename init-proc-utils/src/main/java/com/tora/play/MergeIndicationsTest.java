package com.tora.play;

import java.util.*;

/**
 * Created by SEGEVM on 11/7/2019.
 */
public class MergeIndicationsTest {
    public static void main(String[] args) {
        new MergeIndicationsTest();
    }
    public MergeIndicationsTest() {
        List<ListOfLetters> indications= new ArrayList<>();
        List<ListOfLetters> init= Arrays.asList(
                new ListOfLetters(new int[]{1,2}),
                new ListOfLetters(new int[]{2,3}),
                new ListOfLetters(new int[]{3,4}),
                new ListOfLetters(new int[]{4,5}),
                new ListOfLetters(new int[]{6,7}),
                new ListOfLetters(new int[]{7,8})
        );
        indications.addAll(init);
        execute(indications);
        //printIndications(execute(indications));
    }
    private List<ListOfLetters> execute(List<ListOfLetters> indications) {
        Map<Integer,ListOfLetters> prefixMap=new HashMap();
        Map<Integer,ListOfLetters> suffixMap=new HashMap();
        for (ListOfLetters letters : indications) {
            prefixMap.put(letters.get(0),letters);
            suffixMap.put(letters.get(letters.getLength()-1),letters);
        }
        List<ListOfLetters> newIndications=new ArrayList();
        for (ListOfLetters currentListOfLetters : indications) {
            ListOfLetters tmp=new ListOfLetters(currentListOfLetters.letters);
            for (int prefix : prefixMap.keySet()) {
                if (prefix==tmp.get(tmp.getLength()-1)) {
                    ListOfLetters listOfLetters2=prefixMap.get(prefix);
                    ListOfLetters both = mergeListsOfLetters(tmp,listOfLetters2);
                    newIndications.add(both);
                    tmp=new ListOfLetters(both.letters);
                }
            }
        }

        mergeIndications(indications,newIndications);
        printIndications(indications);
        return indications;
    }




    private void mergeIndications(List<ListOfLetters> target, List<ListOfLetters> src) {
        for (ListOfLetters letters : src)
        if (!target.contains(letters)) {
            target.add(letters);
        }
    }

    private void printIndications(List<ListOfLetters> indications) {
        for (ListOfLetters currentLetters : indications) {
            StringBuilder sb=new StringBuilder("{");
            for (int letter : currentLetters.getAll()) {
                sb.append(letter);
            }
            sb.append("}");
            System.out.println(sb.toString());
        }
    }

    private ListOfLetters mergeListsOfLetters(ListOfLetters listOfLetters1, ListOfLetters listOfLetters2) {
        int[] newLetters = new int [listOfLetters1.getLength()+listOfLetters2.getLength()-1];
        System.arraycopy(listOfLetters1.getAll(),0,newLetters,0,listOfLetters1.getLength());
        System.arraycopy(listOfLetters2.getAll(),1,newLetters,listOfLetters1.getLength(),listOfLetters2.getLength()-1);
        return new ListOfLetters(newLetters);
    }

    class ListOfLetters {
        int[] letters;
        private ListOfLetters(int[] letters) {
            this.letters=letters;
        }
        @Override
        public boolean equals(Object obj) {
            if (obj == null || ! (obj instanceof ListOfLetters)) {
                return false;
            }
            ListOfLetters listOfLetters=(ListOfLetters)obj;
            return (Arrays.equals(this.letters, listOfLetters.letters));
        }

        private int get(int idx) {
            return letters[idx];
        }

        private int[] getAll() {
            return letters;
        }

        private int getLength() {
            return letters.length;
        }
    }
}
/*
1,2
2,3
3,4



 */