package com.tora.backend.endpoints.rest.core;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.connectors.amqp.api.PreTrainProcessingConnector;
import com.tora.backend.domain.messaging.PreTrainRequest;
import com.tora.backend.domain.messaging.TrainPageStatus;
import com.tora.backend.domain.messaging.TrainResults;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.enums.PageTrainStatusEnum;
import com.tora.backend.domain.model.enums.ToraCharacterType;
import com.tora.backend.domain.model.enums.TrainStatusEnum;
import com.tora.backend.endpoints.rest.api.interfaces.TrainApi;
import com.tora.backend.endpoints.rest.api.model.LettersCollection;
import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.services.api.ToraService;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

import static com.tora.backend.common.profiles.ImageProcessingConstants.MAX_LETTERS_PER_PAGE;

/**
 * Created by SEGEVM on 7/15/2019.
 */
@RestController
public class TrainApiEndpoint implements TrainApi {

    private final ToraService toraService;
    private final PreTrainProcessingConnector preTrainProcessingConnector;
    private final SecurityManagerInt securityManager;

    @Autowired
    public TrainApiEndpoint(final ToraService toraService,
                            final PreTrainProcessingConnector preTrainProcessingConnector,
                            final SecurityManagerInt securityManager) {
        this.toraService=toraService;
        this.preTrainProcessingConnector=preTrainProcessingConnector;
        this.securityManager=securityManager;
    }

    @Override
    public ResponseEntity<String> trainFirstPage() {
        PreTrainRequest preTrainRequest = new PreTrainRequest(1, 1, MAX_LETTERS_PER_PAGE,0);
        preTrainRequest.setFirstPage(true);
        preTrainRequest.setNeuralNetworkEnum(NeuralNetworkEnum.FIRST_PAGE);
        toraService.updateTrainResults(new TrainResults(
                null,
                null,
                TrainStatusEnum.TRAIN_PENDING,
                null,
                0,
                null,
                CommonMethods.getMachineName()));
        toraService.updatePageTrainStatus(new TrainPageStatus(
                1,
                PageTrainStatusEnum.PRE_TRAIN_PENDING,
                null,
                0,
                null));
        preTrainProcessingConnector.publish(preTrainRequest);
        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }

    @Override
    public ResponseEntity<String> trainPages(@ApiParam(value = "" ,required=true )  @Valid @RequestBody LettersCollection letters) {

        for (Integer psn : letters.getIncludePages()) {
            int part=letters.getPart()!=null?letters.getPart():0;
            PreTrainRequest preTrainRequest = new PreTrainRequest(psn, letters.getIncludePages().size(), letters.getMaxPerLetter(),part);
            if (!CommonMethods.isEmpty(letters.getFilterLetters())) {
                for (Integer letterInt : letters.getFilterLetters()) {
                    preTrainRequest.addSpecificLetters(ToraCharacterType.forindexNumber(letterInt));
                }
            }
            toraService.updateTrainResults(new TrainResults(
                    null,
                    null,
                    TrainStatusEnum.TRAIN_IN_PROC,
                    null,
                    0,
                    null,
                    CommonMethods.getMachineName()));
            toraService.updatePageTrainStatus(new TrainPageStatus(
                    psn,
                    PageTrainStatusEnum.PRE_TRAIN_PENDING,
                    null,
                    0,
                    null));
            preTrainProcessingConnector.publish(preTrainRequest);
        }

        return new ResponseEntity<>(securityManager.getTransactionId(), HttpStatus.OK);
    }
}
