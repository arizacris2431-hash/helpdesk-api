package com.helpDesk.comment.dto;

import com.helpDesk.comment.entity.AnnotationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(

        @NotBlank(message = "El comentario es obligatorio")
        @Size(max = 1000, message = "El comentario tiene un límite de 1000 caracteres")
        String content,

        @NotNull(message = "El tipo de anotacion es obligatorio")
        AnnotationType annotationType
) {
}
