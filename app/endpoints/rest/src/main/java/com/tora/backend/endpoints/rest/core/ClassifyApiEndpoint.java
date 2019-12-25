package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.endpoints.rest.api.interfaces.ClassifyApi;
import com.tora.backend.endpoints.rest.api.model.PagesCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class ClassifyApiEndpoint implements ClassifyApi {

    private final ToraService toraService;

    @Autowired
    public ClassifyApiEndpoint(final ToraService toraService) {
        this.toraService=toraService;
    }


    @Override
    public ResponseEntity<UploadViewCollection> classifyPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody PagesCollection pages) {
        List<ClassifyResponse> classifyResponseList=toraService.getClassifyResults(pages.getPages());
        UploadViewCollection uploadViewResponses=new UploadViewCollection();
        for (ClassifyResponse classifyResponse : classifyResponseList) {
            UploadViewResponse uploadViewResponse = RestMappers.mapClassifyResponseToUploadViewResponse(classifyResponse);
            uploadViewResponses.add(uploadViewResponse);
        }
        return new ResponseEntity<>(uploadViewResponses, HttpStatus.OK);
    }
}
