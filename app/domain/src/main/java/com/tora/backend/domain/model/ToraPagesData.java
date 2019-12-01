package com.tora.backend.domain.model;

import com.tora.backend.domain.model.enums.NosachType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Created by SEGEVM on 7/7/2019.
 */
public class ToraPagesData {
    NosachType nosachType;
    Map<Integer,Page> allPages;

    public ToraPagesData(NosachType nosachType) {
        this.nosachType = nosachType;
        this.allPages = new LinkedHashMap<>();
    }

    public void addPage(Page page) {
        allPages.put(page.getPageIndex(),page);
    }

    public NosachType getNosachType() {
        return nosachType;
    }

    public void setNosachType(NosachType nosachType) {
        this.nosachType = nosachType;
    }

    public Map<Integer,Page> getAllPages() {
        return allPages;
    }

    public void setAllPages(Map<Integer,Page> allPages) {
        this.allPages = allPages;
    }
}
