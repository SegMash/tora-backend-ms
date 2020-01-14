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
            transactionId = Optional.ofNullable(httpRequest.getHeader(SecurityConstants.HEADER_X_TRANSACTION_ID_LOWER));
            if (transactionId.isPresent()) {
                securityManager.setTransactionId(transactionId.get());
            } else {
                securityManager.setTransactionId(UUID.randomUUID().toString());
            }
        }
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        res.setHeader("Access-Control-Allow-Origin", req.getHeader("Origin"));
        res.setHeader("Access-Control-Allow-Credentials", "true");
        res.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
        res.setHeader("Access-Control-Max-Age", "3600");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept, X-Requested-With, remember-me, X-User, X-TransactionID");

        Optional<String> user = Optional.ofNullable(httpRequest.getHeader(SecurityConstants.HEADER_X_USER));
        if (user.isPresent()) {
            securityManager.setUserName(user.get());
            chain.doFilter(request, response);
        } else {
            user = Optional.ofNullable(httpRequest.getHeader(SecurityConstants.HEADER_X_USER_LOWER));
            if (user.isPresent()) {
                securityManager.setUserName(user.get());
                chain.doFilter(request, response);
            } else {
                /*httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                httpResponse.setContentType("application/json");
                httpResponse.getWriter().append("{\"message\" : \"HTTP header '" + SecurityConstants.HEADER_X_USER + "' is missing\"}");*/
                securityManager.setUserName("default");
                chain.doFilter(request, response);
            }
        }
    }
}
