package io.novelis.blogplatform.article.repository;


import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.impl.JPAQueryFactory;
import io.novelis.blogplatform.article.entity.Article;
import io.novelis.blogplatform.article.entity.QArticle;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

import static io.novelis.blogplatform.article.entity.QArticle.article;

@Repository
@RequiredArgsConstructor
public class ArticleRepositoryImpl implements ArticleRepositoryCustom {

    private final JPAQueryFactory queryFactory;

//    @Override
//    public Page<Article> search(String keyword , Pageable pageable){
//        QArticle qArticle = article;
//
//        List<Article>  content = queryFactory
//                .selectFrom(article)
//                .where(
//                        keyword != null && !keyword.isBlank()
//                                ? article.title.containsIgnoreCase(keyword)
//                                :null
//                )
//                .offset(pageable.getOffset())
//                .limit(pageable.getPageSize())
//                .fetch();
//
//
//        Long total = queryFactory
//                .select(article.count())
//                .from(article)
//                .where(
//                        keyword != null && !keyword.isBlank()
//                                ? article.title.containsIgnoreCase(keyword)
//                                : null
//                )
//                .fetchOne();
//
//        return new PageImpl<>(content, pageable, total);
//    }

    @Override
    public Page<Article> search(
            String keyword,
            Long authorId,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Pageable pageable
    ) {

        QArticle article = QArticle.article;

        BooleanBuilder predicate = new BooleanBuilder();

        // 🔍 keyword → title + content
        if (keyword != null && !keyword.isBlank()) {
            predicate.and(
                    article.title.containsIgnoreCase(keyword)
                            .or(article.content.containsIgnoreCase(keyword))
            );
        }

        // author
        if (authorId != null) {
            predicate.and(article.author.id.eq(authorId));
        }

        // dateFrom
        if (dateFrom != null) {
            predicate.and(article.createdAt.goe(dateFrom));
        }

        // dateTo
        if (dateTo != null) {
            predicate.and(article.createdAt.loe(dateTo));
        }

        List<Article> content = queryFactory
                .selectFrom(article)
                .where(predicate)
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        Long total = queryFactory
                .select(article.count())
                .from(article)
                .where(predicate)
                .fetchOne();

        return new PageImpl<>(content, pageable, total);
    }

}
