package com.tora.backend.endpoints.rest.core;

import com.tora.backend.connectors.amqp.api.ClassifyProcessingConnector;
import com.tora.backend.connectors.amqp.api.PaginationProcessingConnector;
import com.tora.backend.domain.local.UserProfileHolder;
import com.tora.backend.domain.messaging.ClassifyProcessingRequest;
import com.tora.backend.domain.messaging.PaginationProcessingRequest;
import com.tora.backend.domain.messaging.StatusUpdateRequest;
import com.tora.backend.domain.model.enums.ImageStatusEnum;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.endpoints.rest.api.interfaces.ClassifyApi;
import com.tora.backend.endpoints.rest.api.model.PagesCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewCollection;
import com.tora.backend.endpoints.rest.api.model.UploadViewResponse;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class ClassifyApiEndpoint implements ClassifyApi {

    private final ToraService toraService;
    private final UserProfileHolder userProfileHolder;
    private final ClassifyProcessingConnector classifyProcessingConnector;
    private final PaginationProcessingConnector paginationProcessingConnector;
    private final SecurityManagerInt securityManager;

    @Autowired
    public ClassifyApiEndpoint(final ToraService toraService,
                               final UserProfileHolder userProfileHolder,
                               final ClassifyProcessingConnector classifyProcessingConnector,
                               final PaginationProcessingConnector paginationProcessingConnector,
                               final SecurityManagerInt securityManager) {
        this.toraService=toraService;
        this.userProfileHolder=userProfileHolder;
        this.classifyProcessingConnector=classifyProcessingConnector;
        this.paginationProcessingConnector=paginationProcessingConnector;
        this.securityManager=securityManager;
    }


    @Override
    public ResponseEntity<String> doClassifyPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody PagesCollection pages) {
        UploadViewCollection uploadViewResponses=new UploadViewCollection();
        int part=pages.getPart()!=null?pages.getPart():0;
        if (pages.getMinCorrectChance()!=null) {
            userProfileHolder.setMinCorrectChance(pages.getMinCorrectChance());
        }
        /*if (pages.getNosach()!=null) {
            userProfileHolder.setNosachType(NosachType.valueOf(pages.getNosach().toString()));
        }*/
        //For single process - we should sort the pages by number!
        Collections.sort(pages.getPages());
        for (Integer psn : pages.getPages()) {
            toraService.updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_PROCESSED_PRE_CLASSIFIED));
            ClassifyProcessingRequest classifyProcessingRequest = new ClassifyProcessingRequest(
                    userProfileHolder.getUserProfile(),
                    psn,
                    null,
                    null,
                    part
            );
            classifyProcessingConnector.publish(classifyProcessingRequest);
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<String> doClassifyPagination(@ApiParam(value = "" ,required=true )  @Valid @RequestBody PagesCollection pages) {
        Collections.sort(pages.getPages());
        for (Integer psn : pages.getPages()) {
            toraService.updateActionStatus(new StatusUpdateRequest(
                    psn,
                    ImageStatusEnum.PAGE_PAGINATION_PENDING));
            PaginationProcessingRequest paginationProcessingRequest = new PaginationProcessingRequest(
                    psn,
                    null
            );
            if (null!=pages.getMaxLettersPerPage()) {
                paginationProcessingRequest.setMaxLettersPerPage(pages.getMaxLettersPerPage());
            }
            paginationProcessingConnector.publish(paginationProcessingRequest);
        }
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<UploadViewCollection> getClassifyPages(@ApiParam(value = "The id of the page",required=true) @PathVariable("psn") Integer psn) {
        List<ClassifyResponse> classifyResponseList=toraService.getClassifyResults(Arrays.asList(psn));
        UploadViewCollection uploadViewResponses=new UploadViewCollection();
        for (ClassifyResponse classifyResponse : classifyResponseList) {
            UploadViewResponse uploadViewResponse = RestMappers.mapClassifyResponseToUploadViewResponse(classifyResponse);
            uploadViewResponses.add(uploadViewResponse);
        }
        return new ResponseEntity<>(uploadViewResponses, HttpStatus.OK);
    }
}
