package com.distributed.notification.controller;

import com.distributed.notification.dto.SendMessageRequest;
import com.distributed.notification.model.Message;
import com.distributed.notification.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class NotificationController {

    private final MessageService messageService;

    public NotificationController(MessageService messageService) {
        this.messageService = messageService;
    }

    // Бусад peer-ээс ирсэн мессежийг хүлээн авах
    @PostMapping("/notifications")
    public ResponseEntity<Void> receiveNotification(@RequestBody Message message) {
        messageService.processIncoming(message);
        return ResponseEntity.ok().build();
    }

    // Шинэ мессеж үүсгэж бүх peer уруу тараах
    @PostMapping("/send")
    public ResponseEntity<Message> sendMessage(@Valid @RequestBody SendMessageRequest request) {
        Message message = Message.builder()
                .text(request.getText())
                .type(request.getType())
                .targetMessageId(request.getTargetMessageId())
                .build();
        Message saved = messageService.send(message);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Хадгалсан мессежийн түүх
    @GetMapping("/messages")
    public ResponseEntity<List<Message>> getMessages() {
        return ResponseEntity.ok(messageService.getAllMessages());
    }
}
