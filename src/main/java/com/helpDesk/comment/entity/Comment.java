package com.helpDesk.comment.entity;

import com.helpDesk.ticket.entity.Ticket;
import com.helpDesk.user.entity.User;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
@Getter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "created_by_id")
    private User createdBy;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "annotation_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AnnotationType annotationType;

    public Comment(Ticket ticket, User createdBy, String content, AnnotationType annotationType) {
        this.ticket = ticket;
        this.createdBy = createdBy;
        this.content = content;
        this.annotationType = annotationType;
    }

    @PrePersist
    public void prePersist () {
        this.createdAt = LocalDateTime.now();
    }

}
