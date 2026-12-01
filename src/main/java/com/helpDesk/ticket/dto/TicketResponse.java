package com.helpDesk.ticket.dto;

import com.helpDesk.ticket.entity.Type;

import java.time.LocalDateTime;

public record TicketResponse (
        Long id,
        String title,
        String description,
        String status,
        String priority,
        Type type,
        String categoryName,
        String createdByName,
        LocalDateTime createdAt,
        String assignedToName
){
}
