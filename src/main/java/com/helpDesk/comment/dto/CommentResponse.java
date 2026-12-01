package com.helpDesk.comment.dto;

import com.helpDesk.comment.entity.AnnotationType;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long ticketId,
        String createdByName,
        String content,
        LocalDateTime createdAt,
        AnnotationType annotationType

) {
}
