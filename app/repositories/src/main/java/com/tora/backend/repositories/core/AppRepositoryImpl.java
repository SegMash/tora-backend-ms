/*
 * AppRepositoryImpl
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
package com.tora.backend.repositories.core;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.tora.backend.common.Config;
import com.tora.backend.domain.model.Entity;
import com.tora.backend.repositories.api.AppRepository;

@Service
public class AppRepositoryImpl implements AppRepository {

    private final Config config;

    @Autowired
    public AppRepositoryImpl(Config config) {
        this.config = config;
    }

    @Override
    public Entity get() {
        Entity entity = new Entity();
        entity.setText(config.getGreeting());
        return entity;
    }
}