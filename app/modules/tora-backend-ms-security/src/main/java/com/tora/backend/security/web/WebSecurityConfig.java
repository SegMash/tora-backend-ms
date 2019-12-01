package com.tora.backend.security.web;

import com.tora.backend.security.api.SecurityManagerInt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Created by SEGEVM on 10/22/2019.
 */
@Configuration
@EnableWebSecurity
@Order(SecurityProperties.BASIC_AUTH_ORDER - 10)
public class WebSecurityConfig extends WebSecurityConfigurerAdapter {
    private final SecurityManagerInt securityManager;

    @Autowired
    public WebSecurityConfig(SecurityManagerInt securityManager) {
        super(true);
        this.securityManager = securityManager;
        //this.requestMatcherProvider = requestMatcherProvider;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.addFilterAfter(new SecurityFilter(securityManager), UsernamePasswordAuthenticationFilter.class);
        //http.requestMatcher(requestMatcherProvider.create()).addFilterAt(
          //      );
    }
}
