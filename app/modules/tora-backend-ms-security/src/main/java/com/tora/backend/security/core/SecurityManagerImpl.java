package com.tora.backend.security.core;

import com.tora.backend.security.api.SecurityManagerInt;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 10/22/2019.
 */
@Service
public class SecurityManagerImpl implements SecurityManagerInt {
    ThreadLocal<String> userName=new ThreadLocal<>();
    ThreadLocal<String> transactionId=new ThreadLocal<>();

    @Override
    public void setUserName(String userName) {
        this.userName.set(userName);
    }

    @Override
    public String getUserName() {
        if (userName.get()==null) {
            return "default";
        }
        return userName.get();
    }

    @Override
    public void setTransactionId(String transId) {
        this.transactionId.set(transId);
    }

    @Override
    public String getTransactionId() {
        if (transactionId.get()==null) {
            return "";
        } else {
            return transactionId.get();
        }
    }


}
