package com.acme.shop.article;

public class ArticleNotFoundException extends RuntimeException {

    public ArticleNotFoundException(long id) {
        super("Article " + id + " not found");
    }
}
