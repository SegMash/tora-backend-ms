package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.endpoints.rest.api.interfaces.ClassifyApiDelegate;
import com.tora.backend.endpoints.rest.api.model.PagesCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.services.api.ToraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@Service
public class ClassifyApiEndpoint implements ClassifyApiDelegate {

    private final ToraService toraService;

    @Autowired
    public ClassifyApiEndpoint(final ToraService toraService) {
        this.toraService=toraService;
    }


    @Override
    public ResponseEntity<UploadViewCollection> classifyPages(PagesCollection pages) {
        List<ClassifyResponse> classifyResponseList=toraService.classifyPages(pages.getPages(),pages.isFetchOnly());
        UploadViewCollection uploadViewResponses=new UploadViewCollection();
        for (ClassifyResponse classifyResponse : classifyResponseList) {
            UploadViewResponse uploadViewResponse = RestMappers.mapClassifyResponseToUploadViewResponse(classifyResponse);
            uploadViewResponses.add(uploadViewResponse);
        }
        return new ResponseEntity<>(uploadViewResponses, HttpStatus.OK);
    }
}
