package com.tora.backend.security.api;

/**
 * Created by SEGEVM on 10/22/2019.
 */
public interface SecurityManagerInt {
    void setUserName(String userName);
    String getUserName();
    void setTransactionId(String transId);
    String getTransactionId();
}
