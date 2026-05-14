package com.distributed.notification.pattern.observer;

import com.distributed.notification.model.Message;
import jakarta.annotation.PostConstruct;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

// Observer: шинэ мессеж ирэхэд WebSocket клиентүүдэд real-time илгээнэ
@Component
public class WebSocketBroadcastListener implements MessageEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final EventBus eventBus;

    public WebSocketBroadcastListener(SimpMessagingTemplate messagingTemplate, EventBus eventBus) {
        this.messagingTemplate = messagingTemplate;
        this.eventBus = eventBus;
    }

    @PostConstruct
    public void register() {
        eventBus.subscribe(this);
    }

    @Override
    public void onMessage(Message message) {
        messagingTemplate.convertAndSend("/topic/messages", message);
    }
}
