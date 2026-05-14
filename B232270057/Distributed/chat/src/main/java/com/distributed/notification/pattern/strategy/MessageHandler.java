package com.distributed.notification.pattern.strategy;

import com.distributed.notification.model.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class MessageHandler implements NotificationHandler {

    private static final Logger log = LoggerFactory.getLogger(MessageHandler.class);

    @Override
    public void handle(Message message) {
        log.info("[MESSAGE] from={} text={}", message.getFromAddress(), message.getText());
    }
}
