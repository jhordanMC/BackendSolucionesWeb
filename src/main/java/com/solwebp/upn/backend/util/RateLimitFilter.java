package com.solwebp.upn.backend.util;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    // Buckets separados por IP para cada endpoint sensible
    private final ConcurrentHashMap<String, Bucket> loginBuckets    = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> reenviarBuckets = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Bucket> registroBuckets = new ConcurrentHashMap<>();

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {

        String uri = req.getRequestURI();
        String ip  = resolverIp(req);

        Bucket bucket = switch (uri) {
            // 5 intentos por minuto — evita fuerza bruta en login
            case "/api/v1/auth/login"    -> loginBuckets.computeIfAbsent(ip, k -> crearBucket(5, Duration.ofMinutes(1)));
            // 3 reenvíos por 5 minutos — evita spam de correos 2FA
            case "/api/v1/auth/reenviar" -> reenviarBuckets.computeIfAbsent(ip, k -> crearBucket(3, Duration.ofMinutes(5)));
            // 5 registros por hora — evita creación masiva de cuentas
            case "/api/v1/auth/registro" -> registroBuckets.computeIfAbsent(ip, k -> crearBucket(5, Duration.ofHours(1)));
            default -> null;
        };

        if (bucket != null && !bucket.tryConsume(1)) {
            res.setStatus(429);
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"mensaje\":\"Demasiados intentos. Intenta nuevamente más tarde.\"}");
            return;
        }

        chain.doFilter(req, res);
    }

    private Bucket crearBucket(int tokens, Duration periodo) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(tokens, Refill.intervally(tokens, periodo)))
                .build();
    }

    // Respeta X-Forwarded-For cuando el app está detrás de un proxy/Azure
    private String resolverIp(HttpServletRequest req) {
        String forwarded = req.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }
}
