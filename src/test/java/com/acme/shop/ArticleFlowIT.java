package com.acme.shop;

import static org.assertj.core.api.Assertions.assertThat;

import com.acme.shop.article.ArticleController.ArticleResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.kafka.KafkaContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
class ArticleFlowIT {

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private KafkaContainer kafka;

    @Test
    void createsPublishesAndAnnouncesAnArticle() {
        ResponseEntity<ArticleResponse> created = http.postForEntity(
                "/api/articles", Map.of("title", "Hello", "body", "First article"), ArticleResponse.class);
        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        long id = created.getBody().id();

        try (KafkaConsumer<String, String> consumer = consumer()) {
            consumer.subscribe(List.of("article-events"));
            consumer.poll(Duration.ofSeconds(2));

            ArticleResponse published =
                    http.postForObject("/api/articles/" + id + "/publish", null, ArticleResponse.class);
            assertThat(published.published()).isTrue();

            ConsumerRecord<String, String> event = pollOne(consumer);
            assertThat(event.key()).isEqualTo(String.valueOf(id));
            assertThat(event.value()).contains("\"title\":\"Hello\"");
        }

        List<ArticleResponse> listed = http.exchange(
                        "/api/articles", HttpMethod.GET, null,
                        new ParameterizedTypeReference<List<ArticleResponse>>() {})
                .getBody();
        assertThat(listed).extracting(ArticleResponse::id).contains(id);
    }

    @Test
    void sitemapListsPublishedArticles() {
        long id = http.postForObject(
                        "/api/articles", Map.of("title", "Mapped", "body", "In the sitemap"),
                        ArticleResponse.class)
                .id();
        http.postForObject("/api/articles/" + id + "/publish", null, ArticleResponse.class);

        String sitemap = http.getForObject("/sitemap.xml", String.class);

        assertThat(sitemap).contains("<loc>http://localhost:8080/articles/" + id + "</loc>");
    }

    private KafkaConsumer<String, String> consumer() {
        return new KafkaConsumer<>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "test-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class));
    }

    private static ConsumerRecord<String, String> pollOne(KafkaConsumer<String, String> consumer) {
        long deadline = System.currentTimeMillis() + 15_000;
        while (System.currentTimeMillis() < deadline) {
            for (ConsumerRecord<String, String> record : consumer.poll(Duration.ofMillis(500))) {
                return record;
            }
        }
        throw new AssertionError("No article event received within 15 seconds");
    }
}
