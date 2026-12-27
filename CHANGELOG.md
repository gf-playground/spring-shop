# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.2.0] - 2026-11-30

### Added

- `GET /sitemap.xml` lists the articles for search engines.
- Publishing an article announces it on the `article-events` Kafka topic.

## [0.1.0] - 2026-10-15

### Added

- Create, read, list and publish articles through `/api/articles`.
- PostgreSQL storage with Flyway migrations.
