/*
 * Application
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
package com.tora.backend.startup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = { "com.tora.backend"})
public class Application {
  public static void main(String[] args) {
    final SpringApplication app =
        new SpringApplicationBuilder(Application.class)
            .properties("spring.config.name:application,environment")
            .build();
    app.run(args);
  }
}