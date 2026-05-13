package com.distributed.notification;

import static org.assertj.core.api.Assertions.assertThat;

import com.distributed.notification.model.MessageType;
import com.distributed.notification.pattern.factory.HandlerFactory;
import com.distributed.notification.pattern.strategy.AnnouncementHandler;
import com.distributed.notification.pattern.strategy.MessageHandler;
import com.distributed.notification.pattern.strategy.ReactionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HandlerFactoryTest {

    private HandlerFactory handlerFactory;

    @BeforeEach
    void setUp() {
        handlerFactory = new HandlerFactory(
                new MessageHandler(),
                new AnnouncementHandler(),
                new ReactionHandler());
    }

    @Test
    void getHandler_returnsMessageHandler() {
        assertThat(handlerFactory.getHandler(MessageType.MESSAGE))
                .isInstanceOf(MessageHandler.class);
    }

    @Test
    void getHandler_returnsAnnouncementHandler() {
        assertThat(handlerFactory.getHandler(MessageType.ANNOUNCEMENT))
                .isInstanceOf(AnnouncementHandler.class);
    }

    @Test
    void getHandler_returnsReactionHandler() {
        assertThat(handlerFactory.getHandler(MessageType.REACTION))
                .isInstanceOf(ReactionHandler.class);
    }
}
