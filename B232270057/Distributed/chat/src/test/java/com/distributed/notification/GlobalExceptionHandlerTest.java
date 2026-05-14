package com.distributed.notification;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.distributed.notification.controller.GlobalExceptionHandler;
import com.distributed.notification.controller.NotificationController;
import com.distributed.notification.service.MessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;

@WebMvcTest(controllers = {NotificationController.class, GlobalExceptionHandler.class})
class GlobalExceptionHandlerTest {

    @Autowired MockMvc mockMvc;
    @MockBean MessageService messageService;

    @Test
    void illegalArgument_returns400WithErrorBody() throws Exception {
        doThrow(new IllegalArgumentException("Message id is required"))
                .when(messageService).processIncoming(any());

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"MESSAGE\",\"text\":\"hi\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Message id is required"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void validation_returns400() throws Exception {
        mockMvc.perform(post("/api/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"type\":\"MESSAGE\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }
}
