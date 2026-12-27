# How to publish an article

1. Create a draft:

   ```sh
   curl -X POST localhost:8080/api/articles \
     -H 'Content-Type: application/json' \
     -d '{"title": "Hello", "body": "First article"}'
   ```

2. Publish it with the `id` from the response:

   ```sh
   curl -X POST localhost:8080/api/articles/1/publish
   ```

Publishing sets `publishedAt` and sends an `ArticlePublishedEvent` to the `article-events` topic, keyed by the article ID. Publishing an article twice does nothing the second time.
