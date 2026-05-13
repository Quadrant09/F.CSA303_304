package com.distributed.notification;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.distributed.notification.controller.PeerController;
import com.distributed.notification.model.Peer;
import com.distributed.notification.model.PeerStatus;
import com.distributed.notification.service.PeerManager;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PeerController.class)
class PeerControllerTest {

    @Autowired MockMvc mockMvc;
    @MockBean PeerManager peerManager;

    @Test
    void addPeer_returns200() throws Exception {
        doNothing().when(peerManager).addPeer(any());

        mockMvc.perform(post("/api/peers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"192.168.1.2:8080\"}"))
                .andExpect(status().isOk());

        verify(peerManager).addPeer("192.168.1.2:8080");
    }

    @Test
    void addPeer_missingAddress_returns400() throws Exception {
        mockMvc.perform(post("/api/peers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"address\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPeers_returnsList() throws Exception {
        Peer peer = Peer.builder()
                .address("192.168.1.2:8080")
                .status(PeerStatus.ACTIVE)
                .build();
        when(peerManager.getAllPeers()).thenReturn(List.of(peer));

        mockMvc.perform(get("/api/peers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].address").value("192.168.1.2:8080"));
    }

    @Test
    void removePeer_returns204() throws Exception {
        doNothing().when(peerManager).removePeer(any());

        mockMvc.perform(delete("/api/peers/192.168.1.2:8080"))
                .andExpect(status().isNoContent());

        verify(peerManager).removePeer("192.168.1.2:8080");
    }
}
