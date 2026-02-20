package io.novelis.blogplatform.article.mapper;

import io.novelis.blogplatform.article.dto.ArticleDetailsResponse;
import io.novelis.blogplatform.article.dto.ArticleResponse;
import io.novelis.blogplatform.article.entity.Article;
import io.novelis.blogplatform.comment.dto.CommentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ArticleMapper {

    @Mapping(source = "author.username", target = "author")
    ArticleResponse toResponse(Article article);

    @Mapping(source = "article.author.username", target = "author")
    ArticleDetailsResponse toDetailsResponse(
            Article article,
            List<CommentResponse> comments,
            long likeCount,
            boolean likedByCurrentUser
    );
}