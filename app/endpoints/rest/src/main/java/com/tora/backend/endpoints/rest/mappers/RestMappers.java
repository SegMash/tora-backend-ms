package com.tora.backend.endpoints.rest.mappers;

import com.tora.backend.common.CommonMethods;
import com.tora.backend.domain.local.UserProfile;
import com.tora.backend.domain.messaging.FineTuningRequest;
import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.PageData;
import com.tora.backend.domain.model.enums.FineTuningAlgorithm;
import com.tora.backend.domain.model.enums.HumashType;
import com.tora.backend.domain.model.enums.PasukType;
import com.tora.backend.domain.model.enums.PerekType;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.LetterResponse;
import com.tora.backend.domain.response.UploadResponse;
import com.tora.backend.endpoints.rest.api.model.*;
import org.apache.tomcat.util.codec.binary.Base64;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

import static com.tora.backend.common.CommonMethods.getEncodedBytesAsString;

/**
 * Created by SEGEVM on 8/4/2019.
 */
public class RestMappers {
    public static UploadViewResponse mapUploadResponseToUploadViewResponse(UploadResponse uploadResponse) {
        UploadViewResponse uploadViewResponse=new UploadViewResponse();
        uploadViewResponse.setPsn(uploadResponse.getPsn());
        uploadViewResponse.setThreshold(uploadResponse.getThreshold());
        uploadViewResponse.setNumOfExpectedLetters(uploadResponse.getNumOfExpectedLetters());
        uploadViewResponse.setNumOfFoundLetters(uploadResponse.getListOfLetters().size());
        return uploadViewResponse;
    }

    public static UploadViewResponse mapClassifyResponseToUploadViewResponse(ClassifyResponse classifyResponse) {
        UploadViewResponse uploadViewResponse=new UploadViewResponse();
        uploadViewResponse.setPsn(classifyResponse.getPsn());
        uploadViewResponse.setPagePrefix(classifyResponse.getPagePrefix());

        if (!CommonMethods.isEmpty(classifyResponse.getLetterResponses())) {
            uploadViewResponse.setClassify(mapListLetterResponseToClassifyViewResponse(classifyResponse.getLetterResponses()));
        }
        return uploadViewResponse;
    }

    public static ClassifyViewResponse mapListLetterResponseToClassifyViewResponse(List<LetterResponse> letterResponses) {
        ClassifyViewResponse classifyViewResponse=new ClassifyViewResponse();
        for (LetterResponse letterResponse : letterResponses) {
            ClassifyViewResponseInner classifyViewResponseInner=new ClassifyViewResponseInner();
            classifyViewResponseInner.setPsn(letterResponse.getPsn());
            classifyViewResponseInner.setLine(letterResponse.getLineNum());
            classifyViewResponseInner.setClassified(letterResponse.getClassified().toString());
            classifyViewResponseInner.setCorrectChance(letterResponse.getCorrectChance());
            classifyViewResponseInner.setShouldBe(letterResponse.getTrained()!=null?letterResponse.getTrained().toString():"?");
            classifyViewResponseInner.setDescription(letterResponse.getResponseLetterReasonText());
            classifyViewResponseInner.setLetterIndex(letterResponse.getLetterIndex());

            EncodedImage encodedLetterImage=new EncodedImage();
            encodedLetterImage.setImageBytesBase64(getEncodedBytesAsString(letterResponse.getLetterImage()));
            encodedLetterImage.setUuid(letterResponse.getImageUUID());
            classifyViewResponseInner.setEncodedClassifiedLetter(encodedLetterImage);

            EncodedImage encodedGridImage=new EncodedImage();
            encodedGridImage.setImageBytesBase64(getEncodedBytesAsString(letterResponse.getWordImage()));
            //We can use the same uuid as the letter!
            encodedGridImage.setUuid(letterResponse.getImageUUID());
            classifyViewResponseInner.setEncodedWordGrid(encodedGridImage);

            ClassifyViewResponseInnerLetterInfo classifyViewResponseInnerLetterInfo=new ClassifyViewResponseInnerLetterInfo();
            classifyViewResponseInnerLetterInfo.setHumashType(letterResponse.getLetterPlaceResponse().getHumashType().toString());
            classifyViewResponseInnerLetterInfo.setPerekType(letterResponse.getLetterPlaceResponse().getPerekType().toString());
            classifyViewResponseInnerLetterInfo.setPasukType(letterResponse.getLetterPlaceResponse().getPasukType().toString());
            classifyViewResponseInnerLetterInfo.setLetterIdxInPage(letterResponse.getLetterPlaceResponse().getLetterIdxInPage());
            classifyViewResponseInnerLetterInfo.setLetterIdxInPasuk(letterResponse.getLetterPlaceResponse().getLetterIdxInPasuk());
            classifyViewResponseInnerLetterInfo.setCountLetters(letterResponse.getLetterPlaceResponse().getCountLetters());
            classifyViewResponseInnerLetterInfo.setText(letterResponse.getLetterPlaceResponse().getText());
            classifyViewResponseInner.setLetterInfo(classifyViewResponseInnerLetterInfo);
            //Map LetterIndications
            if (letterResponse.getLetterIndications()!=null) {
                for (com.tora.backend.domain.model.LetterIndication letterIndication : letterResponse.getLetterIndications()) {
                    if (letterIndication.isHideByDefault()) {
                        continue;
                    }
                    LetterIndication letterIndication1 = new LetterIndication();
                    letterIndication1.setStartX(letterIndication.getStartX());
                    letterIndication1.setEndX(letterIndication.getEndX());
                    letterIndication1.setStartY(letterIndication.getStartY());
                    letterIndication1.setEndY(letterIndication.getEndY());
                    letterIndication1.setIndicationText(letterIndication.getReasonEnum().toString());
                    classifyViewResponseInner.addLetterIndicationsItem(letterIndication1);
                }
            }
            classifyViewResponse.add(classifyViewResponseInner);
        }
        return classifyViewResponse;
    }

    public static EncodedImageArray mapComparableImageDataListToEncodedImageArray(List<LetterImageInfo> letterImageInfoList) {
        EncodedImageArray encodedImageArray=new EncodedImageArray();
        for (LetterImageInfo letterImageInfo : letterImageInfoList) {
            ExtendEncodedImage extendEncodedImage=new ExtendEncodedImage();
            extendEncodedImage.setUuid(letterImageInfo.getUuid());
            BufferedImage image=letterImageInfo.getImage();
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            try {
                ImageIO.write(image, "png", bos);
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
            String comparableImageString = new String(Base64.encodeBase64(bos.toByteArray()));
            extendEncodedImage.setImageBytesBase64(comparableImageString);
            /*if (letterImageInfo.getToraCharacterType()!=null) {
                extendEncodedImage.setLetterChar(letterImageInfo.getToraCharacterType().toString());
                ExtendEncodedImageLetterInfo extendEncodedImageLetterInfo=new ExtendEncodedImageLetterInfo();
                extendEncodedImageLetterInfo.setHumashType(letterImageInfo.getLetterPlaceResponse().getHumashType().toString());
                extendEncodedImageLetterInfo.setLetterIdxInPage(letterImageInfo.getLetterPlaceResponse().getLetterIdxInPage());
                extendEncodedImageLetterInfo.setLetterIdxInPasuk(letterImageInfo.getLetterPlaceResponse().getLetterIdxInPasuk());
                extendEncodedImageLetterInfo.setLetterIdxInWord(letterImageInfo.getLetterPlaceResponse().getLetterIdxInWord());
                extendEncodedImageLetterInfo.setPasukType(letterImageInfo.getLetterPlaceResponse().getPasukType().toString());
                extendEncodedImageLetterInfo.setPerekType(letterImageInfo.getLetterPlaceResponse().getPerekType().toString());
                extendEncodedImage.setLetterInfo(extendEncodedImageLetterInfo);
            }*/


            encodedImageArray.add(extendEncodedImage);
        }
        return encodedImageArray;
    }

    public static PageData mapPageInfoToPageData(PageTrainInputPageInfo pageInfo) {
        HumashType humashType=HumashType.forHebrewName(pageInfo.getBookTitle());
        PerekType perekType=PerekType.forHebrewName(pageInfo.getPerek());
        PasukType pasukType=PasukType.forHebrewName(pageInfo.getPasuk());
        PageData pageData=new PageData(humashType,perekType,pasukType,pageInfo.getWord(),pageInfo.getLines(),0);
        return pageData;
    }

    public static FineTuningRequest mapFineThresholdTuningRequestToFineTuningRequest(UserProfile userProfile, int psn, FineThresholdTuningRequest fineThresholdTuningRequest) {
        FineTuningRequest fineTuningRequest=new FineTuningRequest();
        fineTuningRequest.setUserProfile(userProfile);
        fineTuningRequest.setPsn(psn);
        fineTuningRequest.setAlgorithm(FineTuningAlgorithm.valueOf(fineThresholdTuningRequest.getAlgoruthim().toString()));
        fineTuningRequest.setMinThreshold(fineThresholdTuningRequest.getMinThreshold());
        fineTuningRequest.setMaxThreshold(fineThresholdTuningRequest.getMaxThreshold());
        fineTuningRequest.setJumpValue(fineThresholdTuningRequest.getJumpValue());
        return fineTuningRequest;
    }
}

