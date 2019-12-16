package com.tora.backend.startup;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = { "com.tora.backend"})
public class Application {
  public static void main(String[] args) {
    final SpringApplication app =
        new SpringApplicationBuilder(Application.class)
            .properties("spring.config.name:application,environment")
            .build();
    ConfigurableApplicationContext ctx=app.run(args);
  }
}