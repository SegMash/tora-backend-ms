package com.tora.backend.common.helpers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by SEGEVM on 2/10/2020.
 */
public abstract class ExecuteWithRetries<T> {
    private final Logger logger = LoggerFactory.getLogger(getClass());

    abstract protected T  execute();

    public T run(int sleep, int maxRetries, boolean nullRestriction)  {
        int retry=0;
        Exception exception=null;
        while (retry<maxRetries) {
            try {
                T t = this.execute();
                if (nullRestriction && t == null) {
                    throw new Exception("ExecuteWithRetries return null");
                }
                return t;
            } catch (Exception e) {
                exception=e;
            }
            retry++;
            logger.info(String.format("Execute With Retries. Try %d of %d",retry,maxRetries));
            try {
                Thread.sleep(sleep);
            } catch (InterruptedException e) {}
        }
        throw new RuntimeException(exception);
    }
}
