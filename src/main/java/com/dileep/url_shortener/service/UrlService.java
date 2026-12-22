package com.dileep.url_shortener.service;

import com.dileep.url_shortener.entity.ShortUrl;
import com.dileep.url_shortener.repository.ShortUrlRepository;
import com.dileep.url_shortener.util.Base62Encoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UrlService {

    private final ShortUrlRepository repo;
    // Fast in-memory cache-aside layer (shortCode -> ShortUrl)
    private final Map<String, ShortUrl> cache = new ConcurrentHashMap<>();

    public UrlService(ShortUrlRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public ShortUrl createShortUrl(String originalUrl, String customAlias, Integer expiryDays) {
        String normalizedUrl = normalizeUrl(originalUrl);
        LocalDateTime expiresAt = (expiryDays != null && expiryDays > 0)
                ? LocalDateTime.now().plusDays(expiryDays)
                : null;

        ShortUrl entity = new ShortUrl(normalizedUrl, expiresAt);

        if (customAlias != null && !customAlias.isBlank()) {
            String alias = customAlias.trim().replaceAll("[^a-zA-Z0-9_-]", "");
            if (alias.length() < 3 || alias.length() > 32) {
                throw new IllegalArgumentException("Custom alias must be 3–32 alphanumeric characters.");
            }
            if (repo.existsByShortCode(alias)) {
                throw new IllegalStateException("Alias '" + alias + "' is already taken.");
            }
            entity.setShortCode(alias);
            entity = repo.save(entity);
        } else {
            // Save first to obtain DB auto-increment ID, then encode with Base62
            entity = repo.save(entity);
            entity.setShortCode(Base62Encoder.encode(entity.getId()));
            entity = repo.save(entity);
        }

        cache.put(entity.getShortCode(), entity);
        return entity;
    }

    public ShortUrl resolve(String shortCode) {
        ShortUrl url = cache.computeIfAbsent(shortCode, code ->
                repo.findByShortCode(code)
                        .orElseThrow(() -> new IllegalArgumentException("Short link not found: " + code))
        );

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            cache.remove(shortCode);
            throw new IllegalStateException("This short link has expired.");
        }
        return url;
    }

    public List<ShortUrl> getAllUrls() {
        return repo.findAll();
    }

    @Transactional
    public void deleteUrl(Long id) {
        repo.findById(id).ifPresent(url -> {
            cache.remove(url.getShortCode());
            repo.delete(url);
        });
    }

    private String normalizeUrl(String url) {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("URL cannot be empty.");
        }
        String trimmed = url.trim();
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "https://" + trimmed;
        }
        return trimmed;
    }
}