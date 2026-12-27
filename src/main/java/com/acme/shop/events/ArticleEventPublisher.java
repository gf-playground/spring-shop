package com.acme.shop.events;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class ArticleEventPublisher {

    private final KafkaTemplate<String, ArticlePublishedEvent> kafka;
    private final String topic;

    public ArticleEventPublisher(
            KafkaTemplate<String, ArticlePublishedEvent> kafka,
            @Value("${shop.events.topic}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(ArticlePublishedEvent event) {
        kafka.send(topic, String.valueOf(event.articleId()), event);
    }
}
