package com.dileep.url_shortener.exception;

public class UrlExpiredException extends RuntimeException {
    public UrlExpiredException(String shortCode) {
        super("Short link '" + shortCode + "' has expired.");
    }
}
