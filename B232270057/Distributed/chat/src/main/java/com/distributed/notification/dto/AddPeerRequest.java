package com.distributed.notification.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddPeerRequest {
    @NotBlank
    private String address;
}
