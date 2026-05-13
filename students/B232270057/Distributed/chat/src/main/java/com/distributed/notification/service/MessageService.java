package com.distributed.notification.service;

import com.distributed.notification.model.Message;
import java.util.List;

public interface MessageService {
    void processIncoming(Message message);
    Message send(Message message);
    List<Message> getAllMessages();
}
