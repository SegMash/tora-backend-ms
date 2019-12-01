package com.tora.backend.endpoints.rest;

import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;

/**
 * Created by SEGEVM on 10/19/2019.
 */
@Component
public class ImageBackgroundHelper {
    ConcurrentHashMap<String,Future<UploadViewResponse>> concurrentHashMap;
    ExecutorService executor;
    int x;


    public ImageBackgroundHelper() {
        executor = Executors.newFixedThreadPool(3);
        concurrentHashMap = new ConcurrentHashMap<>();
    }


    public void submitCallable(String id, Callable<UploadViewResponse> callable) {
        Future<UploadViewResponse> future=executor.submit(callable);
        concurrentHashMap.put(id,future);
    }

    public float getStatusOfAll(String processId) {
        int countAll=concurrentHashMap.size();
        if (countAll==0) {
            return 1;
        }
        int isDone=0;
        for (Future future : concurrentHashMap.values()) {
            if (future.isDone()) {
                isDone++;
            }
        }
        float p=(float)isDone/countAll;
        return p;
    }

    public UploadViewCollection getAllResponse() {
        UploadViewCollection uploadViewResponses=new UploadViewCollection();
        for (Future<UploadViewResponse> future : concurrentHashMap.values()) {
            try {
                uploadViewResponses.add(future.get());
            } catch (InterruptedException e) {
                e.printStackTrace();
            } catch (ExecutionException e) {
                e.printStackTrace();
            }
        }
        concurrentHashMap.clear();
        return uploadViewResponses;
    }

}
