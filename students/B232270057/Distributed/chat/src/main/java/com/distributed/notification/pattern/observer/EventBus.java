package com.distributed.notification.pattern.observer;

import com.distributed.notification.model.Message;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

// Observer pattern: мессежийг бүртгэлтэй listener бүрт дамжуулна
@Component
public class EventBus {

    private final List<MessageEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(MessageEventListener listener) {
        listeners.add(listener);
    }

    public void publish(Message message) {
        for (MessageEventListener listener : listeners) {
            listener.onMessage(message);
        }
    }
}
