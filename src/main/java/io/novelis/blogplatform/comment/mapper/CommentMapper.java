package io.novelis.blogplatform.comment.mapper;

import io.novelis.blogplatform.comment.dto.CommentResponse;
import io.novelis.blogplatform.comment.entity.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(source = "author.username", target = "author")
    CommentResponse toResponse(Comment comment);
}