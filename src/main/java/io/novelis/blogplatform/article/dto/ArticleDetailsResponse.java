package io.novelis.blogplatform.article.dto;

import io.novelis.blogplatform.comment.dto.CommentResponse;

import java.time.LocalDateTime;
import java.util.List;

public record ArticleDetailsResponse(

        Long id,
        String title,
        String content,
        String slug,
        String author,
        LocalDateTime createdAt,
        long likeCount,
        boolean likedByCurrentUser,
        List<CommentResponse> comments
) {}