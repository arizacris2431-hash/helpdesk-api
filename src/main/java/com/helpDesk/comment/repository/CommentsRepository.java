package com.helpDesk.comment.repository;

import com.helpDesk.comment.entity.AnnotationType;
import com.helpDesk.comment.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentsRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByTicketIdOrderByCreatedAtAsc (Long ticketId);
    List<Comment> findByTicketIdAndAnnotationTypeOrderByCreatedAtAsc (Long ticketId, AnnotationType annotationType);

}
