package com.tora.backend.security.web;

import com.tora.backend.security.api.SecurityManagerInt;
import com.tora.backend.security.core.SecurityConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.filter.GenericFilterBean;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Created by SEGEVM on 10/22/2019.
 */
public class SecurityFilter extends GenericFilterBean {
    private final SecurityManagerInt securityManager;

    @Autowired
    public SecurityFilter(SecurityManagerInt securityManager) {
        this.securityManager = securityManager;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        final HttpServletRequest httpRequest = HttpServletRequest.class.cast(request);
        final HttpServletResponse httpResponse = HttpServletResponse.class.cast(response);

        Optional<String> transactionId = Optional.ofNullable(httpRequest.getHeader(SecurityConstants.HEADER_X_TRANSACTION_ID));
        if (transactionId.isPresent()) {
            securityManager.setTransactionId(transactionId.get());
        } else {
            securityManager.setTransactionId(UUID.randomUUID().toString());
        }

        Optional<String> user = Optional.ofNullable(httpRequest.getHeader(SecurityConstants.HEADER_X_USER));
        if (user.isPresent()) {
            securityManager.setUserName(user.get());
            chain.doFilter(request, response);
        } else {
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            httpResponse.setContentType("application/json");
            httpResponse.getWriter().append("{\"message\" : \"HTTP header '"+SecurityConstants.HEADER_X_USER+"' is missing\"}");
        }
    }
}
