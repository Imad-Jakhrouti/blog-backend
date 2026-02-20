package io.novelis.blogplatform.article.service;


import io.novelis.blogplatform.article.dto.*;
import io.novelis.blogplatform.article.entity.Article;
import io.novelis.blogplatform.article.entity.ArticleLike;
import io.novelis.blogplatform.article.mapper.ArticleMapper;
import io.novelis.blogplatform.article.repository.ArticleLikeRepository;
import io.novelis.blogplatform.article.repository.ArticleRepository;
import io.novelis.blogplatform.comment.dto.CommentResponse;
import io.novelis.blogplatform.comment.mapper.CommentMapper;
import io.novelis.blogplatform.comment.repository.CommentRepository;
import io.novelis.blogplatform.comment.service.CommentService;
import io.novelis.blogplatform.common.dto.PageResponse;
import io.novelis.blogplatform.common.exception.BusinessException;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArticleService {
    private final ArticleRepository articleRepository;
    private final ArticleMapper articleMapper;
    private final CommentRepository commentRepository;
    private final CommentMapper commentMapper;
    private final AuthenticatedUserService authenticatedUserService;
    private final ArticleLikeRepository articleLikeRepository;

    @Transactional(readOnly = true)
    public ArticleResponse getArticleBySlug(String slug) {
        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException(  "Article not found with slug: " + slug));

        return articleMapper.toResponse(article);
    }

    @Transactional(readOnly = true)
    public ArticleDetailsResponse getArticleDetails(String slug) {

        User currentUser = authenticatedUserService.getCurrentUser();

        Article article = articleRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));

        List<CommentResponse> comments = commentRepository
                .findByArticleId(article.getId())
                .stream()
                .map(commentMapper::toResponse)
                .toList();

        long likeCount =
                articleLikeRepository.countByArticleId(article.getId());

        boolean likedByCurrentUser =
                articleLikeRepository.existsByUserIdAndArticleId(
                        currentUser.getId(),
                        article.getId()
                );

        return articleMapper.toDetailsResponse(
                article,
                comments,
                likeCount,
                likedByCurrentUser
        );
    }


    @Transactional(readOnly = true)
    public PageResponse<MyArticleResponse> getMyArticles(Pageable pageable) {

        String keycloakId = authenticatedUserService.getUserId();

        Page<Article> page =
                articleRepository.findByAuthorKeycloakId(keycloakId, pageable);

        List<MyArticleResponse> content = page.getContent()
                .stream()
                .map(this::mapToMyArticleResponse)
                .toList();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }



    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> getAllArticles(Pageable pageable) {

        User currentUser = authenticatedUserService.getCurrentUser();

        Page<Article> page = articleRepository.findAll(pageable);

        List<ArticleResponse> content = page.getContent()
                .stream()
                .map(article -> mapToArticleResponse(article, currentUser))
                .toList();

        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }


    @PreAuthorize("hasRole('AUTHOR')")
    @Transactional
    public ArticleResponse createArticle(CreateArticleRequest request) {

        User author = authenticatedUserService.getCurrentUser();


        String slug = generateSlug(request.title());

        Article article = Article.builder()
                .title(request.title())
                .content(request.content())
                .slug(slug)
                .author(author)
                .build();

        Article savedArticle = articleRepository.save(article);

        return articleMapper.toResponse(savedArticle);
    }


//    @Transactional(readOnly = true)
//    public PageResponse<ArticleResponse> serchArticles(String keyword, Pageable pageable) {
//        Page<Article> page = articleRepository.search(keyword, pageable);
//        List<ArticleResponse> content = page
//                .map(articleMapper::toResponse)
//                .getContent();
//
//        return new PageResponse<>(
//                content,
//                page.getNumber(),
//                page.getSize(),
//                page.getTotalElements(),
//                page.getTotalPages(),
//                page.isLast()
//                );
//    }

    @Transactional(readOnly = true)
    public PageResponse<ArticleResponse> search(
            String keyword,
            Long authorId,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            Pageable pageable
    ) {

        Page<Article> page = articleRepository.search(
                keyword, authorId, dateFrom, dateTo, pageable
        );

        List<ArticleResponse> content = page
                .map(articleMapper::toResponse)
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
//    @Transactional
//    public ArticleResponse updateArticle(Long id, UpdateArticleRequest request) {
//        Article article = articleRepository.findById(id)
//                .orElseThrow(() -> new ResourceNotFoundException("Article not found with id " + id));
//
//        article.setTitle(request.title());
//        article.setContent(request.content());
//
//        article.setSlug(generateSlug(request.title()));
//
//        return articleMapper.toResponse(articleRepository.save(article));
//    }





    @PreAuthorize("@articleSecurity.isOwner(#articleId) or hasRole('ADMIN')")
    @Transactional
    public ArticleResponse updateArticle(Long articleId, UpdateArticleRequest request) {

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));

        if (request.title() != null) {
            article.setTitle(request.title());
            article.setSlug(generateSlug(request.title()));
        }

        if (request.content() != null) {
            article.setContent(request.content());
        }

        return articleMapper.toResponse(article);
    }

    @PreAuthorize("@articleSecurity.isOwner(#articleId) or hasRole('ADMIN')")
    @Transactional
    public void deleteArticle(Long articleId) {

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));

        articleRepository.delete(article);
    }



    @Transactional
    public void likeArticle(Long articleId) {

        User user = authenticatedUserService.getCurrentUser();

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException("Article not found"));

        boolean alreadyLiked =
                articleLikeRepository.existsByUserIdAndArticleId(
                        user.getId(),
                        articleId
                );

        if (alreadyLiked) {
            throw new BusinessException("Article already liked");
        }

        ArticleLike like = ArticleLike.builder()
                .user(user)
                .article(article)
                .build();

        articleLikeRepository.save(like);
    }


    @Transactional
    public void unlikeArticle(Long articleId) {

        User user = authenticatedUserService.getCurrentUser();

        boolean exists =
                articleLikeRepository.existsByUserIdAndArticleId(
                        user.getId(),
                        articleId
                );

        if (!exists) {
            throw new ResourceNotFoundException("Like not found");
        }

        articleLikeRepository.deleteByUserIdAndArticleId(
                user.getId(),
                articleId
        );
    }


//    @Transactional
//    public void deleteArticle(Long id) {
//
//        if (!articleRepository.existsById(id)) {
//            throw new ResourceNotFoundException("Article not found");
//        }
//
//        commentRepository.deleteByArticleId(id);
//        articleRepository.deleteById(id);
//    }


    // pour ajouter dans article response le nombre de like,
    // et est ce que l'article liker par l'utilisateur connecter ou non
    // et les commentaires du postes
    private ArticleResponse mapToArticleResponse(
            Article article,
            User currentUser
    ) {

        ArticleResponse base = articleMapper.toResponse(article);

        long likeCount =
                articleLikeRepository.countByArticleId(article.getId());

        long commentCount =
                commentRepository.countByArticleId(article.getId());

        boolean likedByCurrentUser =
                articleLikeRepository.existsByUserIdAndArticleId(
                        currentUser.getId(),
                        article.getId()
                );

        return new ArticleResponse(
                base.id(),
                base.title(),
                base.content(),
                base.slug(),
                base.author(),
                base.createdAt(),
                likeCount,
                commentCount,
                likedByCurrentUser
        );
    }


    private MyArticleResponse mapToMyArticleResponse(Article article) {

        long likeCount =
                articleLikeRepository.countByArticleId(article.getId());

        long commentCount =
                commentRepository.countByArticleId(article.getId());

        return new MyArticleResponse(
                article.getId(),
                article.getTitle(),
                article.getSlug(),
                buildPreview(article.getContent()),
                article.getCreatedAt(),
                likeCount,
                commentCount
        );
    }


    // pour generer le slug
    private String generateSlug(String title) {
        return title
                .toLowerCase()
                .replace(" ", "-")
                .replaceAll("[^a-z0-9-]", "");
    }

    private String buildPreview(String content) {

        int maxLength = 150;

        if (content.length() <= maxLength) {
            return content;
        }

        return content.substring(0, maxLength) + "...";
    }

}
