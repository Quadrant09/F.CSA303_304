package com.distributed.notification.pattern.strategy;

import com.distributed.notification.model.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AnnouncementHandler implements NotificationHandler {

    private static final Logger log = LoggerFactory.getLogger(AnnouncementHandler.class);

    @Override
    public void handle(Message message) {
        log.info("[ANNOUNCEMENT] from={} text={}", message.getFromAddress(), message.getText());
    }
}
