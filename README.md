# QuickLink — URL Shortener & Click Analytics Service

A full-stack URL shortener and real-time click analytics web application built with **Java 17**, **Spring Boot**, **Spring Data JPA**, and an **H2 Database**. Features Base62 short code generation, custom aliases, expiration limits, asynchronous click tracking, QR code generation, and a responsive glassmorphic dashboard UI.

## Features

- **Base62 Short Code Generation** — Converts auto-incrementing IDs into compact, URL-safe short links.
- **Custom Aliases & Expiration** — Optional custom aliases (3–32 characters) and configurable link expiration (in days).
- **Fast 302 Redirects** — Resolves short codes and redirects users immediately with HTTP `302 Found`.
- **Asynchronous Click Analytics** — Logs click counts, timestamps, user agents (browser detection), and referrers using `@Async` without slowing down redirects.
- **Global Exception Handling** — Returns structured JSON error responses for invalid URLs, duplicate aliases, expired links, and missing short codes (`400`, `404`, `409`, `410`).
- **Responsive Dashboard UI** — Zero-dependency HTML/CSS/JS frontend featuring KPI summary cards, search & status filtering (`Active` / `Expired`), QR code previews, and a mobile card layout.
- **Docker & Cloud Ready** — Includes a multi-stage `Dockerfile` configured for quick deployment on Render.

## Tech Stack

- **Backend:** Java 17, Spring Boot, Spring Data JPA, Spring Web, Maven
- **Database:** H2 In-Memory Database (`jdbc:h2:mem:shortenerdb`)
- **Frontend:** Vanilla HTML5, CSS3 (Glassmorphism), JavaScript (Fetch API)
- **Deployment:** Docker, Render

## Project Structure

```text
src/main/java/com/dileep/url_shortener/
├── controller/
│   ├── UrlController.java            # REST API & 302 redirect endpoint
│   └── GlobalExceptionHandler.java   # Centralized JSON error handling
├── entity/
│   ├── ShortUrl.java                 # Short link entity
│   └── ClickEvent.java               # Click analytics event entity
├── exception/
│   ├── AliasAlreadyExistsException.java
│   ├── InvalidUrlException.java
│   ├── UrlExpiredException.java
│   └── UrlNotFoundException.java
├── repository/
│   ├── ShortUrlRepository.java
│   └── ClickEventRepository.java
├── service/
│   ├── UrlService.java               # Shortening, validation, and resolution logic
│   └── AnalyticsService.java         # @Async click tracking & recent events
├── util/
│   └── Base62Encoder.java            # Base62 encoding utility
└── UrlShortenerApplication.java
src/main/resources/static/
└── index.html                        # Responsive QuickLink SaaS dashboard
