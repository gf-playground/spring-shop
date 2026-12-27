package com.acme.shop.events;

import java.time.Instant;

public record ArticlePublishedEvent(long articleId, String title, Instant publishedAt) {
}
