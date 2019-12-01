/*
 * AppRepository
 *
 * 2019/07/14 22:21:06
 *
 * Copyright (c) 1996 to 20018 Amdocs Software Systems Limited.
 * All rights reserved.
 *
 * These coded instructions, statements, and computer programs contain
 * unpublished trade secrets and proprietary information of Amdocs
 * Software Systems Limited and are protected by Federal copyright law
 * and trade secret law.  They may not be disclosed to third parties or
 * used or copied or duplicated in any form, in whole or in part, without
 * the prior written consent of Amdocs Software Systems Limited.
 */
package com.tora.backend.repositories.api;

import amten.ml.NeuralNetwork;
import com.tora.backend.domain.model.TORAProfile;
import com.tora.backend.domain.model.enums.NeuralNetworkEnum;
import com.tora.backend.domain.model.image.ImageHolder;
import com.tora.backend.domain.response.ClassifyResponse;
import com.tora.backend.domain.response.UploadResponse;

public interface ToraRepository {
    void saveTORAProfile(TORAProfile toraProfile);
    TORAProfile getTORAProfile();
    //void saveLetterImagesList(List<ComparableImageData> comparableImageDataList, int psn, boolean onlyCache);
    //List<ComparableImageData> getLetterImagesList(int psn);
    void saveImage(int psn, ImageHolder imageHolder, boolean onlyCache);
    ImageHolder getImage(int psn);
    void saveNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum, NeuralNetwork nn);
    NeuralNetwork getNeuralNetwork(NeuralNetworkEnum neuralNetworkEnum);
    void saveUploadResponse(UploadResponse uploadResponse, int psn);
    UploadResponse getUploadResponse(int psn);
    void saveClassifyResponse(int psn, ClassifyResponse classifyResponse);
    ClassifyResponse getClassifyResponse(int psn);
}