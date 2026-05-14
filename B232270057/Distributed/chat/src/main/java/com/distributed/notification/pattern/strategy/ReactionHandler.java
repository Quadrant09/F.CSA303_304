package com.distributed.notification.pattern.strategy;

import com.distributed.notification.model.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ReactionHandler implements NotificationHandler {

    private static final Logger log = LoggerFactory.getLogger(ReactionHandler.class);

    @Override
    public void handle(Message message) {
        log.info(
                "[REACTION] from={} reaction={} targetId={}",
                message.getFromAddress(),
                message.getText(),
                message.getTargetMessageId());
    }
}
