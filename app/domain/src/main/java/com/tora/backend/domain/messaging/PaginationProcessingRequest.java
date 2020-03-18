package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.ComparableImageData;

import java.io.Serializable;
import java.util.List;

import static com.tora.backend.common.profiles.ImageProcessingConstants.MAX_ESTIMATE_PAGE_NUM_OF_LETTERS;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class PaginationProcessingRequest implements Serializable{

    private int psn;
    private int maxLettersPerPage;
    private List<ComparableImageData> comparableImageDataList;

    public PaginationProcessingRequest() {}

    public PaginationProcessingRequest(int psn, List<ComparableImageData> comparableImageDataList) {
        this.psn = psn;
        this.maxLettersPerPage=MAX_ESTIMATE_PAGE_NUM_OF_LETTERS;
        this.comparableImageDataList = comparableImageDataList;
    }

    public int getMaxLettersPerPage() {
        return maxLettersPerPage;
    }

    public void setMaxLettersPerPage(int maxLettersPerPage) {
        this.maxLettersPerPage = maxLettersPerPage;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public List<ComparableImageData> getComparableImageDataList() {
        return comparableImageDataList;
    }

    public void setComparableImageDataList(List<ComparableImageData> comparableImageDataList) {
        this.comparableImageDataList = comparableImageDataList;
    }
}
