package io.novelis.blogplatform.article.dto;

import java.time.LocalDateTime;

public record MyArticleResponse(

        Long id,
        String title,
        String slug,
        String contentPreview,
        LocalDateTime createdAt,

        long likeCount,
        long commentCount

) {}

