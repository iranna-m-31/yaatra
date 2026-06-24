package com.yaatraa.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Simple in-memory rate limiter for auth and AI endpoints in production. */
@Component
@Profile("prod")
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

  private static final long WINDOW_MS = 60_000;

  private final int authLimit;
  private final int aiLimit;
  private final Map<String, Window> windows = new ConcurrentHashMap<>();

  public RateLimitFilter(
      @Value("${yaatraa.rate-limit.auth-per-minute:10}") int authLimit,
      @Value("${yaatraa.rate-limit.ai-per-minute:30}") int aiLimit) {
    this.authLimit = authLimit;
    this.aiLimit = aiLimit;
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {
    String path = request.getRequestURI();
    Integer limit = null;
    if (path.startsWith("/api/auth/")) {
      limit = authLimit;
    } else if ("/api/ai/chat".equals(path)) {
      limit = aiLimit;
    }
    if (limit != null && !allow(clientKey(request, path), limit)) {
      response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
      response.setContentType("application/json");
      response.getWriter().write("{\"message\":\"Too many requests — try again in a minute.\"}");
      return;
    }
    filterChain.doFilter(request, response);
  }

  private static String clientKey(HttpServletRequest request, String path) {
    String forwarded = request.getHeader("X-Forwarded-For");
    String ip =
        forwarded != null && !forwarded.isBlank()
            ? forwarded.split(",")[0].trim()
            : request.getRemoteAddr();
    return ip + ":" + path;
  }

  private boolean allow(String key, int limit) {
    long now = System.currentTimeMillis();
    Window window = windows.computeIfAbsent(key, k -> new Window(now));
    synchronized (window) {
      if (now - window.startMs >= WINDOW_MS) {
        window.startMs = now;
        window.count.set(0);
      }
      return window.count.incrementAndGet() <= limit;
    }
  }

  private static final class Window {
    volatile long startMs;
    final AtomicInteger count = new AtomicInteger(0);

    Window(long startMs) {
      this.startMs = startMs;
    }
  }
}
