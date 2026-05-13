package com.distributed.notification.config;

import com.distributed.notification.model.Peer;
import com.distributed.notification.service.PeerManager;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

// Startup дээр seed peer-үүдтэй холбогдож, тэдний peer жагсаалтыг татна
@Component
public class PeerDiscoveryRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PeerDiscoveryRunner.class);

    private final PeerManager peerManager;
    private final RestTemplate restTemplate;

    @Value("${app.seed.peers:}")
    private String seedPeers;

    public PeerDiscoveryRunner(PeerManager peerManager, RestTemplate restTemplate) {
        this.peerManager = peerManager;
        this.restTemplate = restTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (seedPeers == null || seedPeers.isBlank()) {
            log.info("No seed peers configured");
            return;
        }

        Arrays.stream(seedPeers.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .forEach(this::connectToSeed);
    }

    private void connectToSeed(String seedAddress) {
        try {
            // Seed-ийн peer жагсаалтыг татна
            String url = "http://" + seedAddress + "/api/peers";
            List<Peer> remotePeers = restTemplate.exchange(
                    url, HttpMethod.GET, null,
                    new ParameterizedTypeReference<List<Peer>>() {}).getBody();

            if (remotePeers != null) {
                remotePeers.forEach(p -> peerManager.addPeer(p.getAddress()));
            }
            peerManager.addPeer(seedAddress);

            // Seed-д өөрийгөө бүртгүүлнэ
            registerSelfAt(seedAddress);
            log.info("Connected to seed peer: {}", seedAddress);
        } catch (Exception e) {
            log.warn("Failed to connect to seed {}: {}", seedAddress, e.getMessage());
        }
    }

    private void registerSelfAt(String peerAddress) {
        try {
            String url = "http://" + peerAddress + "/api/peers";
            String self = peerManager.selfAddress();
            restTemplate.postForEntity(url, new java.util.HashMap<>(java.util.Map.of("address", self)), Void.class);
        } catch (Exception e) {
            log.warn("Failed to register self at {}: {}", peerAddress, e.getMessage());
        }
    }
}
