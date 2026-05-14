package com.distributed.notification.service;

import com.distributed.notification.model.Peer;
import java.util.List;

public interface PeerManager {
    void addPeer(String address);
    void removePeer(String address);
    List<Peer> getAllPeers();
    List<Peer> getActivePeers();
    void markInactive(String address);
    void updateLastSeen(String address);
    String selfAddress();
}
