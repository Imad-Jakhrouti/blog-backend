package io.novelis.blogplatform.article.dto;

import java.time.LocalDateTime;

public record ArticleResponse(

        Long id,
        String title,
        String content,
        String slug,
        String author,
        LocalDateTime createdAt,

        long likeCount,
        long commentCount,
        boolean likedByCurrentUser
) {}
