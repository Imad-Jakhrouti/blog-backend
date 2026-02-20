package io.novelis.blogplatform.comment.service;

import io.novelis.blogplatform.article.entity.Article;
import io.novelis.blogplatform.article.repository.ArticleRepository;
import io.novelis.blogplatform.article.service.ArticleService;
import io.novelis.blogplatform.comment.dto.CommentResponse;
import io.novelis.blogplatform.comment.dto.CreateCommentRequest;
import io.novelis.blogplatform.comment.dto.UpdateCommentRequest;
import io.novelis.blogplatform.comment.entity.Comment;
import io.novelis.blogplatform.comment.mapper.CommentMapper;
import io.novelis.blogplatform.comment.repository.CommentRepository;
import io.novelis.blogplatform.common.dto.PageResponse;
import io.novelis.blogplatform.common.exception.ResourceNotFoundException;
import io.novelis.blogplatform.common.security.AuthenticatedUserService;
import io.novelis.blogplatform.user.entity.User;
import io.novelis.blogplatform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final ArticleRepository articleRepository;
    private final CommentMapper commentMapper;
    private final AuthenticatedUserService authenticatedUserService;

    @Transactional
    public CommentResponse createComment(String slug,CreateCommentRequest request) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException( "Article not found with slug: " + slug));


        User author = authenticatedUserService.getCurrentUser();

        Comment comment = Comment.builder()
                .content(request.content())
                .article(article)
                .author(author)
                .build();


        Comment savedComment = commentRepository.save(comment);
        return commentMapper.toResponse(savedComment);
    }


    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> getCommentsByArticleSlug(String slug, Pageable pageable) {
        if(!articleRepository.existsBySlug(slug)){
            throw new ResourceNotFoundException( "Article not found with slug: " + slug);
        }

        Page<Comment> page = commentRepository.findByArticleSlug(slug, pageable);
        List<CommentResponse> content = page
                .map(commentMapper::toResponse)
                .getContent();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()

        );
    }

    @PreAuthorize("@commentSecurity.isOwner(#commentId)")
    @Transactional
    public CommentResponse updateComment(Long commentId, UpdateCommentRequest request) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        comment.setContent(request.content());

        return commentMapper.toResponse(comment);
    }

    @PreAuthorize("@commentSecurity.isOwner(#commentId) or hasRole('ADMIN')")
    @Transactional
    public void deleteComment(Long commentId) {

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Comment not found"));

        commentRepository.delete(comment);
    }



//    @Transactional
//    public void deleteComment(Long id) {
//
//        Comment comment = commentRepository.findById(id)
//                .orElseThrow(() ->
//                        new ResourceNotFoundException("Comment not found with id: " + id)
//                );
//
//        commentRepository.delete(comment);
//    }

}
