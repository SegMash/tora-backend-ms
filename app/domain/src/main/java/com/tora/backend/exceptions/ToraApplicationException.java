package com.tora.backend.exceptions;

/**
 * Created by SEGEVM on 1/28/2020.
 */
public abstract class ToraApplicationException extends RuntimeException {
    public ToraApplicationException(String msg) {
        super(msg);
    }
}
