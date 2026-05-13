package com.distributed.notification.dto;

import com.distributed.notification.model.MessageType;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import lombok.Data;

@Data
public class SendMessageRequest {
    @NotBlank
    private String text;

    private MessageType type;

    // Only for REACTION
    private UUID targetMessageId;
}
