package com.distributed.notification.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @Column(columnDefinition = "VARCHAR(36)")
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MessageType type;

    @JsonProperty("from")
    @Column(name = "from_address")
    private String fromAddress;

    private String text;

    private Long timestamp;

    @Column(name = "received_at")
    private Long receivedAt;

    @Column(name = "sent_by_self")
    private boolean sentBySelf;

    // Only used for REACTION type
    @Column(name = "target_message_id", columnDefinition = "VARCHAR(36)")
    private UUID targetMessageId;
}
