package io.novelis.blogplatform.article.controller;


import io.novelis.blogplatform.article.dto.*;
import io.novelis.blogplatform.article.service.ArticleService;
import io.novelis.blogplatform.common.consts.ApiConstants;
import io.novelis.blogplatform.common.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping(ApiConstants.ARTICLES)
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public PageResponse<ArticleResponse> getAllArticles(Pageable pageable) {
        return articleService.getAllArticles(pageable);
    }

    @GetMapping("/{slug}")
    public ArticleDetailsResponse getArticleDetails(@PathVariable String slug) {
        return articleService.getArticleDetails(slug);
    }

//    @GetMapping("/{slug}")
//    public ArticleResponse getArticleBySlug(@PathVariable String slug) {
//        return articleService.getArticleBySlug(slug);
//    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ArticleResponse createArticle(@Valid @RequestBody CreateArticleRequest request) {
        return  articleService.createArticle(request);
    }

//    @GetMapping("/search")
//    public PageResponse<ArticleResponse> searchArticles(@RequestParam(required = false) String keyword, Pageable pageable) {
//        return articleService.serchArticles(keyword, pageable);
//    }

    @GetMapping("/search")
    public PageResponse<ArticleResponse> search(
                @RequestParam(required = false) String keyword,
                @RequestParam(required = false) Long authorId,
                @RequestParam(required = false) LocalDateTime dateFrom,
                @RequestParam(required = false) LocalDateTime dateTo,
                Pageable pageable
    ) {
        return articleService.search(
                keyword, authorId, dateFrom, dateTo, pageable
        );
    }




    @GetMapping("/me")
    public PageResponse<MyArticleResponse> getMyArticles(Pageable pageable) {
        return articleService.getMyArticles(pageable);
    }
    @PutMapping("/{id}")
    public ArticleResponse updateArticle(
            @PathVariable Long id,
            @RequestBody UpdateArticleRequest request
    ) {
        return articleService.updateArticle(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteArticle(@PathVariable Long id) {
        articleService.deleteArticle(id);
    }



    @PostMapping("/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@PathVariable Long id) {
        articleService.likeArticle(id);
    }

    @DeleteMapping("/{id}/like")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable Long id) {
        articleService.unlikeArticle(id);
    }


}
