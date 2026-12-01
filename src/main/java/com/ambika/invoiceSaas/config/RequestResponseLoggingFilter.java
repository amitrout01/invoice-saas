package com.ambika.invoiceSaas.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(1)
public class RequestResponseLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestResponseLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String uri = req.getRequestURI();

        // Skip static asset spam (css, js, images, webjars, fonts)
        if (uri.startsWith("/assets") || uri.startsWith("/css") || uri.startsWith("/js") ||
            uri.startsWith("/images") || uri.endsWith(".css") || uri.endsWith(".js") ||
            uri.endsWith(".png") || uri.endsWith(".ico") || uri.endsWith(".woff2")) {
            chain.doFilter(request, response);
            return;
        }

        // Setup MDC for user and request tracing
        String traceId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("traceId", traceId);

        String userMobile = resolveUserMobile();
        MDC.put("userMobile", userMobile);

        long startTime = System.currentTimeMillis();
        String method = req.getMethod();
        String clientIp = getClientIp(req);

        log.info("➡️ [REQ-START] [Trace: {}] [Mobile: {}] {} {} from IP: {}", traceId, userMobile, method, uri, clientIp);

        try {
            chain.doFilter(request, response);
        } finally {
            // Refresh userMobile in case authentication happened inside the filter chain (e.g. login/jwt)
            if ("anonymous".equals(userMobile)) {
                String postAuthMobile = resolveUserMobile();
                if (!"anonymous".equals(postAuthMobile)) {
                    MDC.put("userMobile", postAuthMobile);
                    userMobile = postAuthMobile;
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            int status = res.getStatus();

            if (status >= 400) {
                log.warn("⬅️ [REQ-END] [Trace: {}] [Mobile: {}] {} {} -> Status: {} (took {} ms)", traceId, userMobile, method, uri, status, duration);
            } else {
                log.info("⬅️ [REQ-END] [Trace: {}] [Mobile: {}] {} {} -> Status: {} (took {} ms)", traceId, userMobile, method, uri, status, duration);
            }

            MDC.clear();
        }
    }

    private String resolveUserMobile() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
                Object principal = auth.getPrincipal();
                if (principal instanceof com.ambika.invoiceSaas.security.CustomUserDetails cud) {
                    if (cud.getMobileNumber() != null && !cud.getMobileNumber().isBlank()) {
                        return cud.getMobileNumber();
                    }
                }
                return auth.getName();
            }
        } catch (Exception ignored) {}
        return "anonymous";
    }

    private String getClientIp(HttpServletRequest request) {
        String xf = request.getHeader("X-Forwarded-For");
        if (xf != null && !xf.isBlank()) {
            return xf.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
