package com.acme.shop.article;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.time.Instant;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService service;

    public ArticleController(ArticleService service) {
        this.service = service;
    }

    @GetMapping
    public List<ArticleResponse> listPublished() {
        return service.listPublished().stream().map(ArticleResponse::from).toList();
    }

    @GetMapping("/{id}")
    public ArticleResponse get(@PathVariable long id) {
        return ArticleResponse.from(service.get(id));
    }

    @PostMapping
    public ResponseEntity<ArticleResponse> create(@Valid @RequestBody CreateArticleRequest request) {
        Article article = service.create(request.title(), request.body());
        return ResponseEntity.created(URI.create("/api/articles/" + article.getId()))
                .body(ArticleResponse.from(article));
    }

    @PostMapping("/{id}/publish")
    public ArticleResponse publish(@PathVariable long id) {
        return ArticleResponse.from(service.publish(id));
    }

    public record CreateArticleRequest(@NotBlank @Size(max = 200) String title, @NotBlank String body) {
    }

    public record ArticleResponse(long id, String title, String body, boolean published, Instant publishedAt) {

        static ArticleResponse from(Article article) {
            return new ArticleResponse(
                    article.getId(), article.getTitle(), article.getBody(), article.isPublished(),
                    article.getPublishedAt());
        }
    }
}
