package com.tora.backend.common;

import java.util.List;

/**
 * Created by SEGEVM on 7/17/2019.
 */
public class CommonMethods {
    public static boolean isEmpty(String string) {
        if (null==string || string.trim().length()==0) {
            return true;
        }
        return false;
    }

    public static boolean isEmpty(List list) {
        if (list!=null && list.size()>0) {
            return false;
        }
        return true;
    }
}
