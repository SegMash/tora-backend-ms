package com.tora.backend.security.messaging;

import com.tora.backend.security.api.SecurityManagerInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.config.GlobalChannelInterceptor;
import org.springframework.integration.support.MutableMessageHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.stereotype.Component;

import static com.tora.backend.security.core.SecurityConstants.HEADER_X_TRANSACTION_ID;
import static com.tora.backend.security.core.SecurityConstants.HEADER_X_USER;

/**
 * Send/receive message interceptor that takes care of the common NCSO message semantics (e.g. NCSO
 * tenant).
 */
@Component
@GlobalChannelInterceptor
class SecurityChannelInterceptor implements ChannelInterceptor {

  private static final String HEADER_RECEIVE_INDICATOR = AmqpHeaders.DELIVERY_TAG;


  private final Logger logger = LoggerFactory.getLogger(SecurityChannelInterceptor.class);

  private final SecurityManagerInt securityManager;

  @Autowired
  public SecurityChannelInterceptor(SecurityManagerInt securityManager) {
    this.securityManager = securityManager;
  }

  @Override
  public Message<?> preSend(Message<?> message, MessageChannel channel) {
    Message<?> res = message;
    MessageHeaders messageHeaders = message.getHeaders();
    String user = null;
    String transactionId = null;
    if (isReceiving(messageHeaders)) {
      logger.trace("Received message '{}' on channel '{}'", message, channel);
      // get tenant from incoming message header and set it on context
      if (messageHeaders != null) {
        user = messageHeaders.get(HEADER_X_USER, String.class);
        transactionId = messageHeaders.get(HEADER_X_TRANSACTION_ID, String.class);
      }
      if (user != null) {
        securityManager.setUserName(user);
      }
      if (transactionId != null) {
        securityManager.setTransactionId(transactionId);
      }
    } else {
      // add header with current tenant to any outgoing message
      user = securityManager.getUserName();
      transactionId = securityManager.getTransactionId();
      res = addCustomHeaders(message, user, transactionId);
      logger.trace("Sending message '{}' via channel '{}'", message, channel);
    }
    return res;
  }

  private boolean isReceiving(MessageHeaders messageHeaders) {
    Object receiveIndicator = null;
    if (messageHeaders != null) {
      receiveIndicator = messageHeaders.get(HEADER_RECEIVE_INDICATOR);
    }
    return (receiveIndicator != null);
  }

  private Message<?> addCustomHeaders(Message<?> originalMessage, final String user, final String transactionId) {
    if (user == null && transactionId == null) {
      return originalMessage;
    }
    MessageHeaders messageHeaders = new MutableMessageHeaders(originalMessage.getHeaders());
    if (user!=null) {
      messageHeaders.put(HEADER_X_USER, user);
    }
    if (transactionId!=null) {
      messageHeaders.put(HEADER_X_TRANSACTION_ID, transactionId);
    }
    return new GenericMessage<Object>(originalMessage.getPayload(), messageHeaders);
  }
}
