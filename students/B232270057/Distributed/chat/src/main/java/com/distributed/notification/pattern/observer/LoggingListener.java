package com.distributed.notification.pattern.observer;

import com.distributed.notification.model.Message;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LoggingListener implements MessageEventListener {

    private static final Logger log = LoggerFactory.getLogger(LoggingListener.class);

    private final EventBus eventBus;

    public LoggingListener(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    @PostConstruct
    public void register() {
        eventBus.subscribe(this);
    }

    @Override
    public void onMessage(Message message) {
        log.debug("Event published: id={} type={}", message.getId(), message.getType());
    }
}
