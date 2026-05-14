package com.distributed.notification.pattern.observer;

import com.distributed.notification.model.Message;

// Observer pattern: мессеж хүлээн авмагц мэдэгдэл авах listener
public interface MessageEventListener {
    void onMessage(Message message);
}
