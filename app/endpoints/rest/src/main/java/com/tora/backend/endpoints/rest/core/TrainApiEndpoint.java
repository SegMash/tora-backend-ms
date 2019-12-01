package com.tora.backend.endpoints.rest.core;

import com.tora.backend.endpoints.rest.api.interfaces.TrainApiDelegate;
import com.tora.backend.endpoints.rest.api.model.LettersCollection;
import com.tora.backend.services.api.ToraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@Service
public class TrainApiEndpoint implements TrainApiDelegate {

    private final ToraService toraService;

    @Autowired
    public TrainApiEndpoint(final ToraService toraService) {
        this.toraService=toraService;
    }

    @Override
    public ResponseEntity<Void> trainPages(LettersCollection letters) {
        toraService.trainPages(letters.getUuids(),letters.getMaxPerLetter(),letters.getExcludePages(), letters.getIncludePages());
        return null;
    }
}
