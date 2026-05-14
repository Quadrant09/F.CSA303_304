package com.distributed.notification.service;

import com.distributed.notification.model.Message;
import com.distributed.notification.model.MessageType;
import com.distributed.notification.model.Peer;
import com.distributed.notification.pattern.factory.HandlerFactory;
import com.distributed.notification.pattern.observer.EventBus;
import com.distributed.notification.repository.MessageRepository;
import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class MessageServiceImpl implements MessageService {

    private static final Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);

    private final MessageRepository messageRepository;
    private final PeerManager peerManager;
    private final HandlerFactory handlerFactory;
    private final EventBus eventBus;
    private final RestTemplate restTemplate;
    private final ExecutorService executorService;

    // ConcurrentHashMap.newKeySet() — race condition-оос сэргийлсэн thread-safe Set
    private final Set<UUID> processedIds = ConcurrentHashMap.newKeySet();

    public MessageServiceImpl(
            MessageRepository messageRepository,
            PeerManager peerManager,
            HandlerFactory handlerFactory,
            EventBus eventBus,
            RestTemplate restTemplate,
            ExecutorService executorService) {
        this.messageRepository = messageRepository;
        this.peerManager = peerManager;
        this.handlerFactory = handlerFactory;
        this.eventBus = eventBus;
        this.restTemplate = restTemplate;
        this.executorService = executorService;
    }

    // Node дахин эхлэхэд DB-аас processedIds сэргээнэ
    @PostConstruct
    public void restoreProcessedIds() {
        messageRepository.findAll().forEach(m -> processedIds.add(m.getId()));
        log.info("Restored {} processed message IDs from DB", processedIds.size());
    }

    @Override
    public void processIncoming(Message message) {
        if (message.getId() == null) {
            throw new IllegalArgumentException("Message id is required");
        }
        if (message.getType() == null) {
            throw new IllegalArgumentException("Message type is required");
        }

        // Давтагдсан мессежийг хаяна — мөчлөг сэргийлэлт (A→B→C→A)
        if (!processedIds.add(message.getId())) {
            log.debug("Skipping duplicate message: {}", message.getId());
            return;
        }

        message.setSentBySelf(false);
        message.setReceivedAt(Instant.now().toEpochMilli());
        messageRepository.save(message);

        handlerFactory.getHandler(message.getType()).handle(message);
        eventBus.publish(message);

        broadcast(message);
    }

    @Override
    public Message send(Message message) {
        if (message.getId() == null) {
            message.setId(UUID.randomUUID());
        }
        if (message.getType() == null) {
            message.setType(MessageType.MESSAGE);
        }
        if (message.getFromAddress() == null) {
            message.setFromAddress(peerManager.selfAddress());
        }
        if (message.getTimestamp() == null) {
            message.setTimestamp(Instant.now().getEpochSecond());
        }

        message.setSentBySelf(true);
        message.setReceivedAt(Instant.now().toEpochMilli());

        processedIds.add(message.getId());
        messageRepository.save(message);

        handlerFactory.getHandler(message.getType()).handle(message);
        eventBus.publish(message);

        broadcast(message);
        return message;
    }

    @Override
    public List<Message> getAllMessages() {
        return messageRepository.findAll();
    }

    private void broadcast(Message message) {
        List<Peer> peers = peerManager.getActivePeers();
        for (Peer peer : peers) {
            // Мессежийг илгээсэн хаяг руу дахин илгээхгүй
            if (peer.getAddress().equals(message.getFromAddress())) {
                continue;
            }
            // ExecutorService — thread pool ашиглан зэрэг илгээнэ
            executorService.submit(() -> sendToPeer(peer, message));
        }
    }

    private void sendToPeer(Peer peer, Message message) {
        String url = "http://" + peer.getAddress() + "/api/notifications";
        try {
            restTemplate.postForEntity(url, message, Void.class);
            log.debug("Message sent to {}", peer.getAddress());
        } catch (Exception e) {
            log.warn("Failed to send to {}: {}", peer.getAddress(), e.getMessage());
        }
    }
}
