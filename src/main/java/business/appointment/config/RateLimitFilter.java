package business.appointment.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Simple rate limiting filter to prevent brute force attacks and API abuse.
 * Uses a sliding window counter approach with in-memory storage.
 * For production, consider using Redis-based rate limiting.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);

    @Value("${rate.limit.enabled:true}")
    private boolean rateLimitEnabled;

    @Value("${rate.limit.requests:100}")
    private int maxRequests;

    @Value("${rate.limit.window:60000}")
    private long windowMillis;

    // In-memory storage for rate limiting (reset on restart)
    // For production, use Redis or similar distributed cache
    private final ConcurrentHashMap<String, RateLimitCounter> counters = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        if (!rateLimitEnabled) {
            filterChain.doFilter(request, response);
            return;
        }

        // Skip rate limiting for OPTIONS requests (CORS preflight)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String clientIp = getClientIp(request);
        String key = clientIp + ":" + request.getRequestURI();

        if (isRateLimited(key)) {
            logger.warn("Rate limit exceeded for IP: {} on URI: {}", clientIp, request.getRequestURI());
            response.setStatus(429); // HTTP 429 Too Many Requests
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Too many requests\",\"message\":\"Rate limit exceeded. Please try again later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private boolean isRateLimited(String key) {
        long currentTime = System.currentTimeMillis();
        counters.entrySet().removeIf(entry -> entry.getValue().getResetTime() < currentTime);

        RateLimitCounter counter = counters.computeIfAbsent(key,
                k -> new RateLimitCounter(currentTime + windowMillis));

        return counter.incrementAndGet() > maxRequests;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        // Handle multiple IPs in X-Forwarded-For
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private static class RateLimitCounter {
        private final AtomicInteger count = new AtomicInteger(0);
        private final long resetTime;

        public RateLimitCounter(long resetTime) {
            this.resetTime = resetTime;
        }

        public int incrementAndGet() {
            return count.incrementAndGet();
        }

        public long getResetTime() {
            return resetTime;
        }
    }
}
