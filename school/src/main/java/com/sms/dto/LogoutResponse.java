package com.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class LogoutResponse {

    private String message;
    private boolean success;
    private LocalDateTime timestamp;

}