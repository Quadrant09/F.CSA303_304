package com.distributed.notification;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.distributed.notification.model.Peer;
import com.distributed.notification.model.PeerStatus;
import com.distributed.notification.repository.PeerRepository;
import com.distributed.notification.service.PeerManagerImpl;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PeerManagerImplTest {

    @Mock PeerRepository peerRepository;

    @InjectMocks PeerManagerImpl peerManager;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(peerManager, "nodeHost", "localhost");
        ReflectionTestUtils.setField(peerManager, "nodePort", "8080");
    }

    @Test
    void addPeer_savesNewPeer() {
        when(peerRepository.findById("192.168.1.2:8080")).thenReturn(Optional.empty());

        peerManager.addPeer("192.168.1.2:8080");

        verify(peerRepository).save(argThat(p ->
                p.getAddress().equals("192.168.1.2:8080") &&
                p.getStatus() == PeerStatus.ACTIVE));
    }

    @Test
    void addPeer_reactivatesExistingPeer() {
        Peer existing = Peer.builder()
                .address("192.168.1.2:8080")
                .status(PeerStatus.INACTIVE)
                .build();
        when(peerRepository.findById("192.168.1.2:8080")).thenReturn(Optional.of(existing));

        peerManager.addPeer("192.168.1.2:8080");

        verify(peerRepository).save(argThat(p -> p.getStatus() == PeerStatus.ACTIVE));
    }

    @Test
    void addPeer_ignoresSelf() {
        peerManager.addPeer("localhost:8080");
        verify(peerRepository, never()).save(any());
    }

    @Test
    void removePeer_deletesPeer() {
        peerManager.removePeer("192.168.1.2:8080");
        verify(peerRepository).deleteById("192.168.1.2:8080");
    }

    @Test
    void getActivePeers_returnsActiveOnly() {
        List<Peer> active = List.of(Peer.builder().address("a:8080").status(PeerStatus.ACTIVE).build());
        when(peerRepository.findByStatus(PeerStatus.ACTIVE)).thenReturn(active);

        List<Peer> result = peerManager.getActivePeers();
        assertEquals(1, result.size());
    }

    @Test
    void markInactive_setsStatusInactive() {
        Peer peer = Peer.builder().address("a:8080").status(PeerStatus.ACTIVE).build();
        when(peerRepository.findById("a:8080")).thenReturn(Optional.of(peer));

        peerManager.markInactive("a:8080");

        verify(peerRepository).save(argThat(p -> p.getStatus() == PeerStatus.INACTIVE));
    }

    @Test
    void updateLastSeen_setsActiveAndUpdatesTime() {
        Peer peer = Peer.builder().address("a:8080").status(PeerStatus.INACTIVE).build();
        when(peerRepository.findById("a:8080")).thenReturn(Optional.of(peer));

        peerManager.updateLastSeen("a:8080");

        verify(peerRepository).save(argThat(p ->
                p.getStatus() == PeerStatus.ACTIVE && p.getLastSeen() != null));
    }

    @Test
    void selfAddress_returnsHostPort() {
        assertEquals("localhost:8080", peerManager.selfAddress());
    }
}
