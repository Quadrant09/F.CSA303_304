package com.distributed.notification.pattern.factory;

import com.distributed.notification.model.MessageType;
import com.distributed.notification.pattern.strategy.AnnouncementHandler;
import com.distributed.notification.pattern.strategy.MessageHandler;
import com.distributed.notification.pattern.strategy.NotificationHandler;
import com.distributed.notification.pattern.strategy.ReactionHandler;
import org.springframework.stereotype.Component;

// Factory pattern: MessageType-оос хамаарч зөв handler үүсгэж өгнө
@Component
public class HandlerFactory {

    private final MessageHandler messageHandler;
    private final AnnouncementHandler announcementHandler;
    private final ReactionHandler reactionHandler;

    public HandlerFactory(
            MessageHandler messageHandler,
            AnnouncementHandler announcementHandler,
            ReactionHandler reactionHandler) {
        this.messageHandler = messageHandler;
        this.announcementHandler = announcementHandler;
        this.reactionHandler = reactionHandler;
    }

    public NotificationHandler getHandler(MessageType type) {
        return switch (type) {
            case ANNOUNCEMENT -> announcementHandler;
            case REACTION -> reactionHandler;
            default -> messageHandler;
        };
    }
}
