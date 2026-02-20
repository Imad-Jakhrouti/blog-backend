package io.novelis.blogplatform.common.security;

import io.novelis.blogplatform.article.repository.ArticleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ArticleSecurity {

    private final ArticleRepository articleRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public boolean isOwner(Long articleId) {

        String currentUserId = authenticatedUserService.getUserId();

        return articleRepository.findById(articleId)
                .map(article ->
                        article.getAuthor().getKeycloakId().equals(currentUserId)
                )
                .orElse(false);
    }
}