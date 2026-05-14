package com.distributed.notification.controller;

import com.distributed.notification.dto.AddPeerRequest;
import com.distributed.notification.model.Peer;
import com.distributed.notification.service.PeerManager;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/peers")
public class PeerController {

    private final PeerManager peerManager;

    public PeerController(PeerManager peerManager) {
        this.peerManager = peerManager;
    }

    // Шинэ peer бүртгэх
    @PostMapping
    public ResponseEntity<Void> addPeer(@Valid @RequestBody AddPeerRequest request) {
        peerManager.addPeer(request.getAddress());
        return ResponseEntity.ok().build();
    }

    // Peer жагсаалт авах
    @GetMapping
    public ResponseEntity<List<Peer>> getPeers() {
        return ResponseEntity.ok(peerManager.getAllPeers());
    }

    // Peer хасах
    @DeleteMapping("/{address}")
    public ResponseEntity<Void> removePeer(@PathVariable String address) {
        peerManager.removePeer(address);
        return ResponseEntity.noContent().build();
    }
}
