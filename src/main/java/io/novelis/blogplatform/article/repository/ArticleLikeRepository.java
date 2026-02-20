package io.novelis.blogplatform.article.repository;

import io.novelis.blogplatform.article.entity.ArticleLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArticleLikeRepository
        extends JpaRepository<ArticleLike, Long> {

    boolean existsByUserIdAndArticleId(Long userId, Long articleId);
    long countByArticleId(Long articleId);

    void deleteByUserIdAndArticleId(Long userId, Long articleId);



}
