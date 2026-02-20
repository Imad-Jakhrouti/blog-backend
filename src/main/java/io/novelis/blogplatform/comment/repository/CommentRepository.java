package io.novelis.blogplatform.comment.repository;

import io.novelis.blogplatform.comment.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    Page<Comment> findByArticleSlug(String slug, Pageable pageable);

    List<Comment> findByArticleId(Long articleId);

    void deleteByArticleId(Long articleId);

    long countByArticleId(Long articleId);

}
