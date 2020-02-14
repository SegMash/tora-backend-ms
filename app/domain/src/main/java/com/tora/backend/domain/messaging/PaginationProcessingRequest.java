package com.tora.backend.domain.messaging;

import com.tora.backend.domain.model.ComparableImageData;

import java.io.Serializable;
import java.util.List;

/**
 * Created by SEGEVM on 12/4/2019.
 */
public class PaginationProcessingRequest implements Serializable{

    private int psn;
    private int pageCursor=0;
    private List<ComparableImageData> comparableImageDataList;

    public PaginationProcessingRequest() {}

    public PaginationProcessingRequest(int psn, List<ComparableImageData> comparableImageDataList) {
        this.psn = psn;
        this.comparableImageDataList = comparableImageDataList;
    }

    public int getPsn() {
        return psn;
    }

    public void setPsn(int psn) {
        this.psn = psn;
    }

    public int getPageCursor() {
        return pageCursor;
    }

    public void setPageCursor(int pageCursor) {
        this.pageCursor = pageCursor;
    }

    public List<ComparableImageData> getComparableImageDataList() {
        return comparableImageDataList;
    }

    public void setComparableImageDataList(List<ComparableImageData> comparableImageDataList) {
        this.comparableImageDataList = comparableImageDataList;
    }
}
