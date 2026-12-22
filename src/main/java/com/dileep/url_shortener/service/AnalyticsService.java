package com.dileep.url_shortener.service;

import com.dileep.url_shortener.entity.ClickEvent;
import com.dileep.url_shortener.repository.ClickEventRepository;
import com.dileep.url_shortener.repository.ShortUrlRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnalyticsService {

    private final ShortUrlRepository shortUrlRepo;
    private final ClickEventRepository clickEventRepo;

    public AnalyticsService(ShortUrlRepository shortUrlRepo, ClickEventRepository clickEventRepo) {
        this.shortUrlRepo = shortUrlRepo;
        this.clickEventRepo = clickEventRepo;
    }

    @Async
    @Transactional
    public void recordClick(Long shortUrlId, String userAgent, String referrer) {
        shortUrlRepo.findById(shortUrlId).ifPresent(url -> {
            url.setClickCount(url.getClickCount() + 1);
            shortUrlRepo.save(url);

            String cleanAgent = (userAgent != null && userAgent.length() > 200)
                    ? userAgent.substring(0, 200)
                    : userAgent;
            String cleanRef = (referrer == null || referrer.isBlank()) ? "Direct" : referrer;

            clickEventRepo.save(new ClickEvent(url, cleanAgent, cleanRef));
        });
    }

    public List<ClickEvent> getRecentClicks(Long shortUrlId) {
        return clickEventRepo.findTop10ByShortUrlIdOrderByClickedAtDesc(shortUrlId);
    }
}