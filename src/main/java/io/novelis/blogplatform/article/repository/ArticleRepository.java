package io.novelis.blogplatform.article.repository;

import io.novelis.blogplatform.article.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long>, ArticleRepositoryCustom{
    Optional<Article> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Article> findByAuthorKeycloakId(String keycloakId, Pageable pageable);


}
