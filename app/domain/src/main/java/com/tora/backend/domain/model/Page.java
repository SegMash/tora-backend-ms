package com.tora.backend.domain.model;

import java.util.Collection;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by SEGEVM on 7/7/2019.
 */
public class Page {
    int pageIndex;
    PageData pageData;
    int numOfWords;
    int numOfLetters;
    //Queue<BufferedImage> images=new LinkedList<>();
    List<ToraItem> pageItemList=new LinkedList<>();
    List<ToraCharacter> pageItemListNoSpaces=new LinkedList<>();

    public Page(int pageIndex, PageData pageData) {
        this.pageIndex = pageIndex;
        this.pageData = pageData;
    }

    public int getPageIndex() {
        return pageIndex;
    }

    public void setPageIndex(int pageIndex) {
        this.pageIndex = pageIndex;
    }

    public PageData getPageData() {
        return pageData;
    }

    public void setPageData(PageData pageData) {
        this.pageData = pageData;
    }

    public int getNumOfWords() {
        return numOfWords;
    }

    public void setNumOfWords(int numOfWords) {
        this.numOfWords = numOfWords;
    }

    public int getNumOfLetters() {
        return numOfLetters;
    }

    public void setNumOfLetters(int numOfLetters) {
        this.numOfLetters = numOfLetters;
    }

    public List<ToraItem> getPageItemList() {
        return pageItemList;
    }

    public void setPageItemList(List<ToraItem> pageItemList) {
        this.pageItemList = pageItemList;
    }

    public void addPageItem(ToraItem toraItem) {
        pageItemList.add(toraItem);
        if (toraItem instanceof ToraCharacter) {
            pageItemListNoSpaces.add((ToraCharacter)toraItem);
        }
    }

    public void addPageItems(Collection<ToraItem> toraItems) {
        pageItemList.addAll(toraItems);
        for (ToraItem toraItem : toraItems) {
            if (toraItem instanceof ToraCharacter) {
                pageItemListNoSpaces.add((ToraCharacter)toraItem);
            }
        }
    }

    public List<ToraCharacter> getPageItemListNoSpaces() {
        return pageItemListNoSpaces;
    }

    /*public Queue<BufferedImage> getImages() {
        return images;
    }

    public void setImages(Queue<BufferedImage> images) {
        this.images = images;
    }*/
}
