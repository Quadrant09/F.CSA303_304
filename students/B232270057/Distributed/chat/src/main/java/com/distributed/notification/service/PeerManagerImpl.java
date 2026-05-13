package com.distributed.notification.service;

import com.distributed.notification.model.Peer;
import com.distributed.notification.model.PeerStatus;
import com.distributed.notification.repository.PeerRepository;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PeerManagerImpl implements PeerManager {

    private static final Logger log = LoggerFactory.getLogger(PeerManagerImpl.class);

    private final PeerRepository peerRepository;

    @Value("${app.node.host}")
    private String nodeHost;

    @Value("${app.node.port}")
    private String nodePort;

    public PeerManagerImpl(PeerRepository peerRepository) {
        this.peerRepository = peerRepository;
    }

    @Override
    public void addPeer(String address) {
        if (address.equals(selfAddress())) {
            return;
        }
        peerRepository.findById(address).ifPresentOrElse(
                existing -> {
                    existing.setStatus(PeerStatus.ACTIVE);
                    existing.setLastSeen(Instant.now().toEpochMilli());
                    peerRepository.save(existing);
                    log.info("Peer re-activated: {}", address);
                },
                () -> {
                    Peer peer = Peer.builder()
                            .address(address)
                            .status(PeerStatus.ACTIVE)
                            .lastSeen(Instant.now().toEpochMilli())
                            .build();
                    peerRepository.save(peer);
                    log.info("Peer added: {}", address);
                });
    }

    @Override
    public void removePeer(String address) {
        peerRepository.deleteById(address);
        log.info("Peer removed: {}", address);
    }

    @Override
    public List<Peer> getAllPeers() {
        return peerRepository.findAll();
    }

    @Override
    public List<Peer> getActivePeers() {
        return peerRepository.findByStatus(PeerStatus.ACTIVE);
    }

    @Override
    public void markInactive(String address) {
        peerRepository.findById(address).ifPresent(peer -> {
            peer.setStatus(PeerStatus.INACTIVE);
            peerRepository.save(peer);
            log.warn("Peer marked inactive: {}", address);
        });
    }

    @Override
    public void updateLastSeen(String address) {
        peerRepository.findById(address).ifPresent(peer -> {
            peer.setStatus(PeerStatus.ACTIVE);
            peer.setLastSeen(Instant.now().toEpochMilli());
            peerRepository.save(peer);
        });
    }

    @Override
    public String selfAddress() {
        return nodeHost + ":" + nodePort;
    }
}
