package com.distributed.notification;

import static org.mockito.Mockito.*;

import com.distributed.notification.model.Message;
import com.distributed.notification.model.MessageType;
import com.distributed.notification.pattern.observer.EventBus;
import com.distributed.notification.pattern.observer.MessageEventListener;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class EventBusTest {

    @Test
    void publish_notifiesAllListeners() {
        EventBus eventBus = new EventBus();
        MessageEventListener listener1 = mock(MessageEventListener.class);
        MessageEventListener listener2 = mock(MessageEventListener.class);
        eventBus.subscribe(listener1);
        eventBus.subscribe(listener2);

        Message msg = Message.builder()
                .id(UUID.randomUUID())
                .type(MessageType.MESSAGE)
                .text("test")
                .build();

        eventBus.publish(msg);

        verify(listener1).onMessage(msg);
        verify(listener2).onMessage(msg);
    }

    @Test
    void publish_withNoListeners_doesNotThrow() {
        EventBus eventBus = new EventBus();
        Message msg = Message.builder().id(UUID.randomUUID()).type(MessageType.MESSAGE).build();
        eventBus.publish(msg);
    }
}
