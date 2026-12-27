package com.acme.shop.sitemap;

import com.acme.shop.article.Article;
import com.acme.shop.article.ArticleRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SitemapController {

    private final ArticleRepository articles;
    private final String baseUrl;

    public SitemapController(ArticleRepository articles, @Value("${shop.base-url}") String baseUrl) {
        this.articles = articles;
        this.baseUrl = baseUrl;
    }

    @GetMapping(value = "/sitemap.xml", produces = MediaType.APPLICATION_XML_VALUE)
    public String sitemap() {
        StringBuilder xml = new StringBuilder()
                .append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
                .append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        for (Article article : articles.findAll()) {
            xml.append("  <url><loc>")
                    .append(baseUrl)
                    .append("/articles/")
                    .append(article.getId())
                    .append("</loc></url>\n");
        }
        return xml.append("</urlset>\n").toString();
    }
}
