package io.novelis.blogplatform.comment.controller;


import io.novelis.blogplatform.comment.dto.CommentResponse;
import io.novelis.blogplatform.comment.dto.CreateCommentRequest;
import io.novelis.blogplatform.comment.dto.UpdateCommentRequest;
import io.novelis.blogplatform.comment.service.CommentService;
import io.novelis.blogplatform.common.consts.ApiConstants;
import io.novelis.blogplatform.common.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiConstants.ARTICLES +"/{slug}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;


    @GetMapping
    public PageResponse<CommentResponse> getCommentsByArticle(@PathVariable String slug, Pageable pageable) {
        return commentService.getCommentsByArticleSlug(slug,pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse createComment(String Slug,@Valid @RequestBody CreateCommentRequest request) {
        return commentService.createComment(Slug, request);
    }

    @PutMapping("/{id}")
    public CommentResponse updateComment(
            @PathVariable Long id,
            @RequestBody @Valid UpdateCommentRequest request
    ) {
        return commentService.updateComment(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }

}
