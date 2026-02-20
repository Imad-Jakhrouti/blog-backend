package io.novelis.blogplatform.common.security;

import io.novelis.blogplatform.comment.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentSecurity {

    private final CommentRepository commentRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public boolean isOwner(Long commentId) {

        String currentUserId = authenticatedUserService.getUserId();

        return commentRepository.findById(commentId)
                .map(comment ->
                        comment.getAuthor().getKeycloakId().equals(currentUserId)
                )
                .orElse(false);
    }
}
