package com.example.new_market_spring_main.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationDTO {
    private Long id;
    private String message;
    private LocalDateTime sentAt;
    private boolean read;
    private String type;
    private Long customerId;
    private String relatedEntityType;
    private Long relatedEntityId;
}
