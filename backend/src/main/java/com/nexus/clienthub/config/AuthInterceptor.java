package com.nexus.clienthub.config;

import com.nexus.clienthub.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
  private final TokenService tokens;

  public AuthInterceptor(TokenService tokens) {
    this.tokens = tokens;
  }

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
      throws Exception {
    if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
      return true;
    }
    String path = request.getRequestURI();
    if ("/api/auth/login".equals(path) || "/api/health".equals(path)) {
      return true;
    }
    String header = request.getHeader("Authorization");
    if (header == null || !header.startsWith("Bearer ")) {
      reject(response, "Please sign in again.");
      return false;
    }
    Long userId = tokens.userId(header.substring(7).trim());
    if (userId == null) {
      reject(response, "Your session has ended. Sign in again.");
      return false;
    }
    request.setAttribute("userId", userId);
    return true;
  }

  private void reject(HttpServletResponse response, String message) throws Exception {
    response.setStatus(401);
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.setContentType("application/json");
    response.getWriter().write("{\"message\":\"" + message + "\"}");
  }
}
