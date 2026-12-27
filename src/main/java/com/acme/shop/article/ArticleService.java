package com.acme.shop.article;

import com.acme.shop.events.ArticleEventPublisher;
import com.acme.shop.events.ArticlePublishedEvent;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ArticleService {

    private final ArticleRepository articles;
    private final ArticleEventPublisher events;
    private final Clock clock;

    public ArticleService(ArticleRepository articles, ArticleEventPublisher events, Clock clock) {
        this.articles = articles;
        this.events = events;
        this.clock = clock;
    }

    @Transactional
    public Article create(String title, String body) {
        return articles.save(new Article(title, body, clock.instant()));
    }

    @Transactional(readOnly = true)
    public Article get(long id) {
        return articles.findById(id).orElseThrow(() -> new ArticleNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Article> listPublished() {
        return articles.findByPublishedTrueOrderByPublishedAtDesc();
    }

    @Transactional
    public Article publish(long id) {
        Article article = get(id);
        if (article.isPublished()) {
            return article;
        }
        article.publish(clock.instant());
        events.publish(new ArticlePublishedEvent(article.getId(), article.getTitle(), article.getPublishedAt()));
        return article;
    }
}
