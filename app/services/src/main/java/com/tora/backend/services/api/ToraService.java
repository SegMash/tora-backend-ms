package com.tora.backend.services.api;

import com.tora.backend.domain.model.LetterImageInfo;
import com.tora.backend.domain.model.enums.NosachType;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

/**
 * Created by SEGEVM on 7/16/2019.
 */
public interface ToraService {
    UploadResponse uploadImage(NosachType nosachType, BufferedImage image, int psn, Integer threshold, boolean doClassify);
    void trainPages(List<String> lettersList, int maxPerLetter, List<Integer> excludePages, List<Integer> includePages);
    List<ClassifyResponse> classifyPages(List<Integer> psnList, boolean fetchOnly);
    List<LetterImageInfo> getLetters(Integer letterId, Integer letterCount, List<Integer> excludePages);
    Map<String,List<LetterImageInfo>> getLetters(Integer letterCount, List<Integer> excludePages, List<Integer> includePages);
    List<LetterImageInfo> getLetters(Integer psn);

}
