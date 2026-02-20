package io.novelis.blogplatform.comment.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest(

        @NotBlank
        String content

) {}