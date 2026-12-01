package com.helpDesk.comment.controller;

import com.helpDesk.comment.dto.CommentRequest;
import com.helpDesk.comment.dto.CommentResponse;
import com.helpDesk.comment.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tickets/{ticketId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> createComment (@Valid @RequestBody CommentRequest request, @PathVariable Long ticketId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.createComment(request, ticketId));
    }

}
