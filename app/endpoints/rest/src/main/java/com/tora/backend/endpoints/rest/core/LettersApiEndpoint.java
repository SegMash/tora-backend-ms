package com.tora.backend.endpoints.rest.core;

import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.endpoints.rest.api.interfaces.LettersApi;
import com.tora.backend.endpoints.rest.api.model.EncodedImageArray;
import com.tora.backend.endpoints.rest.api.model.LettersSelector;
import com.tora.backend.endpoints.rest.mappers.RestMappers;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class LettersApiEndpoint implements LettersApi {
    private final ToraService toraService;

    @Autowired
    public LettersApiEndpoint(final ToraService toraService) {
        this.toraService=toraService;
    }



    @Override
    public ResponseEntity<EncodedImageArray> getLetters(@ApiParam(value = ""  )  @Valid @RequestBody LettersSelector lettersSelector) {
        List<LetterImageInfo> letterImageInfoList;
        NosachType nosachType=NosachType.valueOf(lettersSelector.getNosach().name());
        if (lettersSelector.getLetterId()!=null && lettersSelector.getLetterId()>0) {
            letterImageInfoList = toraService.getLetters(
                    nosachType,
                    lettersSelector.getLetterId(),
                    lettersSelector.getLetterCount(),
                    lettersSelector.getExcludePages());
        } else {
            if (lettersSelector.getIncludePages().size()!=1) {
                Map<String, List<LetterImageInfo>> lettersMap = toraService.getLetters(nosachType, lettersSelector.getLetterCount(), lettersSelector.getExcludePages(), lettersSelector.getIncludePages());
                letterImageInfoList = new LinkedList<>();
                for (String key : lettersMap.keySet()) {
                    letterImageInfoList.addAll(lettersMap.get(key));
                }
            } else {
                letterImageInfoList = toraService.getLetters(nosachType, lettersSelector.getIncludePages().get(0));
            }
        }
        EncodedImageArray encodedImageArray= RestMappers.mapComparableImageDataListToEncodedImageArray(letterImageInfoList);
        return new ResponseEntity<>(encodedImageArray, HttpStatus.OK);    }
}
