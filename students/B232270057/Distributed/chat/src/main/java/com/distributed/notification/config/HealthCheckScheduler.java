package com.distributed.notification.config;

import com.distributed.notification.model.Peer;
import com.distributed.notification.service.PeerManager;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

// 30 секунд тутамд бүх peer уруу health check хийнэ
@Component
public class HealthCheckScheduler {

    private static final Logger log = LoggerFactory.getLogger(HealthCheckScheduler.class);
    private static final int MAX_FAILURES = 3;

    private final PeerManager peerManager;
    private final RestTemplate restTemplate;

    // Peer тус бүрийн дараалсан алдааны тоо
    private final Map<String, Integer> failureCounts = new ConcurrentHashMap<>();

    public HealthCheckScheduler(PeerManager peerManager, RestTemplate restTemplate) {
        this.peerManager = peerManager;
        this.restTemplate = restTemplate;
    }

    @Scheduled(fixedDelayString = "${app.health.check.interval:30000}")
    public void checkPeerHealth() {
        for (Peer peer : peerManager.getActivePeers()) {
            checkPeer(peer.getAddress());
        }
    }

    void checkPeer(String address) {
        String url = "http://" + address + "/api/health";
        try {
            restTemplate.getForEntity(url, Map.class);
            failureCounts.put(address, 0);
            peerManager.updateLastSeen(address);
        } catch (Exception e) {
            int failures = failureCounts.merge(address, 1, Integer::sum);
            log.warn("Health check failed for {} ({}/{})", address, failures, MAX_FAILURES);
            if (failures >= MAX_FAILURES) {
                peerManager.markInactive(address);
                failureCounts.remove(address);
            }
        }
    }
}
