package com.helpDesk.comment.service;

import com.helpDesk.comment.dto.CommentRequest;
import com.helpDesk.comment.dto.CommentResponse;
import com.helpDesk.comment.entity.AnnotationType;
import com.helpDesk.comment.entity.Comment;
import com.helpDesk.comment.mapper.CommentMapper;
import com.helpDesk.comment.repository.CommentRepository;
import com.helpDesk.common.BusinessRuleViolationException;
import com.helpDesk.common.ForbiddenException;
import com.helpDesk.common.ResourceNotFoundException;
import com.helpDesk.security.CurrentUserService;
import com.helpDesk.ticket.entity.Status;
import com.helpDesk.ticket.entity.Ticket;
import com.helpDesk.ticket.repository.TicketRepository;
import com.helpDesk.user.entity.Role;
import com.helpDesk.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final CurrentUserService currentUserService;
    private final TicketRepository ticketRepository;
    private final CommentMapper commentMapper;

    @Transactional
    public CommentResponse createComment (CommentRequest request, Long ticketId) {

        User user = currentUserService.getCurrentUser();

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket no encontrado"));

        if (!ticket.canBeAccessBy(user)) {
            throw new ResourceNotFoundException("Ticket no encontrado");
        }

        if (Status.CANCELADO.equals(ticket.getStatus()) || Status.CERRADO.equals(ticket.getStatus())) {
            throw new BusinessRuleViolationException("No se pueden agregar comentarios a un ticket en estado CANCELADO/CERRADO");
        }

        if (Role.CLIENTE.equals(user.getRole()) && AnnotationType.INTERNO.equals(request.annotationType())) {
            throw new ForbiddenException("Los clientes solo pueden crear comentarios públicos");
        }

        Comment comment = new Comment(
                ticket,
                user,
                request.content(),
                request.annotationType()
        );

        Comment savedComment = commentRepository.save(comment);

        return commentMapper.toResponse(savedComment);

    }

}
