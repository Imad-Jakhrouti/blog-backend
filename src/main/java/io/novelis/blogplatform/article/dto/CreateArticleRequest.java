package io.novelis.blogplatform.article.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateArticleRequest(

        @NotBlank
        String title,

        @NotBlank
        String content

) {}