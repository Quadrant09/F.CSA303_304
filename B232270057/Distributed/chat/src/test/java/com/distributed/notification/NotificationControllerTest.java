package com.distributed.notification;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.distributed.notification.controller.NotificationController;
import com.distributed.notification.model.Message;
import com.distributed.notification.model.MessageType;
import com.distributed.notification.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @MockBean MessageService messageService;

    @Test
    void receiveNotification_returns200() throws Exception {
        Message msg = Message.builder()
                .id(UUID.randomUUID())
                .type(MessageType.MESSAGE)
                .text("Hello")
                .build();

        doNothing().when(messageService).processIncoming(any());

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(msg)))
                .andExpect(status().isOk());

        verify(messageService).processIncoming(any());
    }

    @Test
    void sendMessage_returns201() throws Exception {
        Message saved = Message.builder()
                .id(UUID.randomUUID())
                .type(MessageType.MESSAGE)
                .text("Hello")
                .build();

        when(messageService.send(any())).thenReturn(saved);

        mockMvc.perform(post("/api/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Hello\",\"type\":\"MESSAGE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.text").value("Hello"));
    }

    @Test
    void sendMessage_missingText_returns400() throws Exception {
        mockMvc.perform(post("/api/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"MESSAGE\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getMessages_returnsList() throws Exception {
        Message msg = Message.builder()
                .id(UUID.randomUUID())
                .type(MessageType.ANNOUNCEMENT)
                .text("Notice")
                .build();

        when(messageService.getAllMessages()).thenReturn(List.of(msg));

        mockMvc.perform(get("/api/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].text").value("Notice"));
    }
}
