package com.distributed.notification.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "peers")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Peer {

    @Id
    private String address;

    @Enumerated(EnumType.STRING)
    private PeerStatus status;

    @Column(name = "last_seen")
    private Long lastSeen;
}
