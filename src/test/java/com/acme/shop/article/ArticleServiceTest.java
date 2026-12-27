package com.acme.shop.article;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.acme.shop.events.ArticleEventPublisher;
import com.acme.shop.events.ArticlePublishedEvent;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ArticleServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-27T10:00:00Z");

    @Mock
    private ArticleRepository articles;

    @Mock
    private ArticleEventPublisher events;

    private ArticleService service;

    @BeforeEach
    void setUp() {
        service = new ArticleService(articles, events, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void createsAnUnpublishedArticle() {
        when(articles.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));

        Article article = service.create("Title", "Body");

        assertThat(article.isPublished()).isFalse();
        assertThat(article.getCreatedAt()).isEqualTo(NOW);
    }

    @Test
    void publishingSetsTheDateAndAnnouncesTheArticle() {
        Article draft = new Article("Title", "Body", NOW);
        ReflectionTestUtils.setField(draft, "id", 1L);
        when(articles.findById(1L)).thenReturn(Optional.of(draft));

        Article published = service.publish(1L);

        assertThat(published.isPublished()).isTrue();
        assertThat(published.getPublishedAt()).isEqualTo(NOW);
        verify(events).publish(any(ArticlePublishedEvent.class));
    }

    @Test
    void publishingTwiceAnnouncesOnlyOnce() {
        Article article = new Article("Title", "Body", NOW);
        article.publish(NOW);
        when(articles.findById(1L)).thenReturn(Optional.of(article));

        service.publish(1L);

        verify(events, never()).publish(any());
    }

    @Test
    void failsForAnUnknownArticle() {
        when(articles.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(9L))
                .isInstanceOf(ArticleNotFoundException.class)
                .hasMessage("Article 9 not found");
    }
}
