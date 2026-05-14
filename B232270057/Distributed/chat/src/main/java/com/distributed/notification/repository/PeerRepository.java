package com.distributed.notification.repository;

import com.distributed.notification.model.Peer;
import com.distributed.notification.model.PeerStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PeerRepository extends JpaRepository<Peer, String> {
    List<Peer> findByStatus(PeerStatus status);
}
