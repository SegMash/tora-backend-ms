/*
 * Config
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
package com.tora.backend.common;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties("app")
public class Config {
    private String greeting;

    public String getGreeting() {
        return greeting;
    }

    public void setGreeting(String greeting) {
        this.greeting = greeting;
    }
}