package com.distributed.notification.pattern.strategy;

import com.distributed.notification.model.Message;

// Strategy pattern: мессежийн төрөл бүрийг өөр өөр аргаар боловсруулна
public interface NotificationHandler {
    void handle(Message message);
}
