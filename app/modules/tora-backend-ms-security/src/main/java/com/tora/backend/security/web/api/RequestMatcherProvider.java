package com.tora.backend.security.web.api;

import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Created by SEGEVM on 10/22/2019.
 */
public interface RequestMatcherProvider {
    RequestMatcher create();
}
