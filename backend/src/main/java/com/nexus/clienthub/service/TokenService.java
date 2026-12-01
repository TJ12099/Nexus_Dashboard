package com.nexus.clienthub.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class TokenService {
  private final Map<String, Long> tokens = new ConcurrentHashMap<>();

  public String issue(Long userId) {
    String token = UUID.randomUUID().toString();
    tokens.put(token, userId);
    return token;
  }

  public Long userId(String token) {
    return token == null ? null : tokens.get(token);
  }

  public void revoke(String token) {
    if (token != null) {
      tokens.remove(token);
    }
  }
}
