package com.helpDesk.comment.mapper;

import com.helpDesk.comment.dto.CommentResponse;
import com.helpDesk.comment.entity.Comment;
import org.springframework.stereotype.Component;

@Component
public class CommentMapper {

    public CommentResponse toResponse (Comment comment) {

        return new CommentResponse(
                comment.getId(),
                comment.getTicket().getId(),
                comment.getCreatedBy().getName(),
                comment.getContent(),
                comment.getCreatedAt(),
                comment.getAnnotationType()
        );
    }
}
