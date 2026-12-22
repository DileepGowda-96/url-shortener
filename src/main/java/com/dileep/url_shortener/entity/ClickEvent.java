package com.dileep.url_shortener.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "click_events")
public class ClickEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "short_url_id", nullable = false)
    private ShortUrl shortUrl;

    private LocalDateTime clickedAt = LocalDateTime.now();

    private String userAgent;

    private String referrer;

    public ClickEvent() {}

    public ClickEvent(ShortUrl shortUrl, String userAgent, String referrer) {
        this.shortUrl = shortUrl;
        this.userAgent = userAgent;
        this.referrer = referrer;
    }

    public Long getId() { return id; }
    public ShortUrl getShortUrl() { return shortUrl; }
    public LocalDateTime getClickedAt() { return clickedAt; }
    public String getUserAgent() { return userAgent; }
    public String getReferrer() { return referrer; }
}