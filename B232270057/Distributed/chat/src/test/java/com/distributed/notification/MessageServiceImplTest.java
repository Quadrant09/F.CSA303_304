package com.distributed.notification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.distributed.notification.model.Message;
import com.distributed.notification.model.MessageType;
import com.distributed.notification.model.Peer;
import com.distributed.notification.model.PeerStatus;
import com.distributed.notification.pattern.factory.HandlerFactory;
import com.distributed.notification.pattern.observer.EventBus;
import com.distributed.notification.pattern.strategy.NotificationHandler;
import com.distributed.notification.repository.MessageRepository;
import com.distributed.notification.service.MessageServiceImpl;
import com.distributed.notification.service.PeerManager;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock MessageRepository messageRepository;
    @Mock PeerManager peerManager;
    @Mock HandlerFactory handlerFactory;
    @Mock EventBus eventBus;
    @Mock RestTemplate restTemplate;
    @Mock ExecutorService executorService;
    @Mock NotificationHandler notificationHandler;

    @InjectMocks MessageServiceImpl messageService;

    @BeforeEach
    void setUp() {
        when(messageRepository.findAll()).thenReturn(List.of());
        messageService.restoreProcessedIds();
    }

    @Test
    void processIncoming_savesAndBroadcasts() {
        Message msg = Message.builder()
                .id(UUID.randomUUID())
                .type(MessageType.MESSAGE)
                .fromAddress("192.168.1.1:8080")
                .text("Hello")
                .build();

        when(handlerFactory.getHandler(MessageType.MESSAGE)).thenReturn(notificationHandler);
        when(peerManager.getActivePeers()).thenReturn(List.of());

        messageService.processIncoming(msg);

        verify(messageRepository).save(msg);
        verify(notificationHandler).handle(msg);
        verify(eventBus).publish(msg);
    }

    @Test
    void processIncoming_skipsDuplicate() {
        UUID id = UUID.randomUUID();
        Message msg = Message.builder()
                .id(id)
                .type(MessageType.MESSAGE)
                .fromAddress("192.168.1.1:8080")
                .text("Hello")
                .build();

        when(handlerFactory.getHandler(any())).thenReturn(notificationHandler);
        when(peerManager.getActivePeers()).thenReturn(List.of());

        messageService.processIncoming(msg);
        messageService.processIncoming(msg); // дахин

        // Зөвхөн нэг удаа хадгална
        verify(messageRepository, times(1)).save(any());
    }

    @Test
    void processIncoming_throwsWhenIdNull() {
        Message msg = Message.builder().type(MessageType.MESSAGE).build();
        assertThrows(IllegalArgumentException.class, () -> messageService.processIncoming(msg));
    }

    @Test
    void processIncoming_throwsWhenTypeNull() {
        Message msg = Message.builder().id(UUID.randomUUID()).build();
        assertThrows(IllegalArgumentException.class, () -> messageService.processIncoming(msg));
    }

    @Test
    void send_generatesIdAndSaves() {
        when(peerManager.selfAddress()).thenReturn("localhost:8080");
        when(handlerFactory.getHandler(any())).thenReturn(notificationHandler);
        when(peerManager.getActivePeers()).thenReturn(List.of());

        Message msg = Message.builder().text("Test").type(MessageType.MESSAGE).build();
        Message result = messageService.send(msg);

        assertNotNull(result.getId());
        assertTrue(result.isSentBySelf());
        verify(messageRepository).save(result);
    }

    @Test
    void send_broadcastsToActivePeers() {
        Peer peer = Peer.builder()
                .address("192.168.1.2:8080")
                .status(PeerStatus.ACTIVE)
                .build();

        when(peerManager.selfAddress()).thenReturn("localhost:8080");
        when(peerManager.getActivePeers()).thenReturn(List.of(peer));
        when(handlerFactory.getHandler(any())).thenReturn(notificationHandler);
        doAnswer(inv -> { ((Runnable) inv.getArgument(0)).run(); return null; })
                .when(executorService).submit(any(Runnable.class));

        Message msg = Message.builder().text("Broadcast").type(MessageType.MESSAGE).build();
        messageService.send(msg);

        verify(executorService).submit(any(Runnable.class));
    }

    @Test
    void getAllMessages_returnsList() {
        when(messageRepository.findAll()).thenReturn(List.of(
                Message.builder().id(UUID.randomUUID()).text("a").build()));
        List<Message> result = messageService.getAllMessages();
        assertEquals(1, result.size());
    }
}
