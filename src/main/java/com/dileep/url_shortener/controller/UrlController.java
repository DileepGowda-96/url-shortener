package com.dileep.url_shortener.controller;

import com.dileep.url_shortener.entity.ClickEvent;
import com.dileep.url_shortener.entity.ShortUrl;
import com.dileep.url_shortener.service.AnalyticsService;
import com.dileep.url_shortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class UrlController {

    private final UrlService urlService;
    private final AnalyticsService analyticsService;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    public UrlController(UrlService urlService, AnalyticsService analyticsService) {
        this.urlService = urlService;
        this.analyticsService = analyticsService;
    }

    public record CreateUrlRequest(String originalUrl, String customAlias, Integer expiryDays) {}

    @PostMapping("/api/urls")
    public ResponseEntity<Map<String, Object>> create(@RequestBody CreateUrlRequest req) {
        ShortUrl created = urlService.createShortUrl(
                req.originalUrl(),
                req.customAlias(),
                req.expiryDays()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @GetMapping("/api/urls")
    public List<Map<String, Object>> listAll() {
        return urlService.getAllUrls()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/api/urls/{shortCode}/analytics")
    public Map<String, Object> analytics(@PathVariable String shortCode) {
        ShortUrl url = urlService.resolve(shortCode);
        List<Map<String, Object>> events = analyticsService.getRecentClicks(url.getId())
                .stream()
                .map(this::toEventResponse)
                .toList();

        Map<String, Object> res = new LinkedHashMap<>(toResponse(url));
        res.put("recentClicks", events);
        return res;
    }

    @DeleteMapping("/api/urls/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        urlService.deleteUrl(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{shortCode:[a-zA-Z0-9_-]{3,32}}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        ShortUrl url = urlService.resolve(shortCode);

        analyticsService.recordClick(
                url.getId(),
                request.getHeader("User-Agent"),
                request.getHeader("Referer")
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(url.getOriginalUrl()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    private Map<String, Object> toResponse(ShortUrl url) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", url.getId());
        map.put("originalUrl", url.getOriginalUrl());
        map.put("shortCode", url.getShortCode());
        map.put("shortUrl", baseUrl + "/" + url.getShortCode());
        map.put("clickCount", url.getClickCount());
        map.put("createdAt", url.getCreatedAt());
        map.put("expiresAt", url.getExpiresAt());
        return map;
    }

    private Map<String, Object> toEventResponse(ClickEvent e) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("clickedAt", e.getClickedAt());
        map.put("userAgent", e.getUserAgent());
        map.put("referrer", e.getReferrer());
        return map;
    }
}
