package com.tora.backend.exceptions;

/**
 * Created by SEGEVM on 1/28/2020.
 */
public class PageNotAlignedException extends ToraApplicationException{

    private int psn;

    public PageNotAlignedException(int psn, String msg) {
        super(msg);
        this.psn=psn;
    }

    public int getPsn() {
        return psn;
    }
}

