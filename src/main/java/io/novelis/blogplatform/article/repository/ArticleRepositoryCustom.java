package io.novelis.blogplatform.article.repository;

import io.novelis.blogplatform.article.entity.Article;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface ArticleRepositoryCustom {

    Page<Article> search(
            String keyword,
            Long authorId,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Pageable pageable
    );

}
