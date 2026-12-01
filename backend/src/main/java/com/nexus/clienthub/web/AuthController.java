package com.nexus.clienthub.web;

import com.nexus.clienthub.dto.ApiModels.LoginResponse;
import com.nexus.clienthub.dto.ApiModels.StaffView;
import com.nexus.clienthub.dto.ApiModels.UserView;
import com.nexus.clienthub.dto.Requests.Login;
import com.nexus.clienthub.dto.Requests.PasswordWrite;
import com.nexus.clienthub.dto.Requests.ProfileWrite;
import com.nexus.clienthub.service.AuthService;
import com.nexus.clienthub.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class AuthController {
  private final AuthService auth;
  private final TokenService tokens;

  public AuthController(AuthService auth, TokenService tokens) {
    this.auth = auth;
    this.tokens = tokens;
  }

  @PostMapping("/auth/login")
  public LoginResponse login(@RequestBody Login body) {
    return auth.login(body.email(), body.password());
  }

  @PostMapping("/auth/logout")
  public Map<String, Boolean> logout(HttpServletRequest request) {
    String header = request.getHeader("Authorization");
    if (header != null && header.startsWith("Bearer ")) {
      tokens.revoke(header.substring(7).trim());
    }
    return Map.of("ok", true);
  }

  @GetMapping("/auth/me")
  public UserView me(@RequestAttribute("userId") Long userId) {
    return auth.me(userId);
  }

  @PutMapping("/auth/me")
  public UserView update(@RequestAttribute("userId") Long userId, @RequestBody ProfileWrite body) {
    return auth.update(userId, body);
  }

  @PostMapping("/auth/me/password")
  public Map<String, Boolean> password(@RequestAttribute("userId") Long userId, @RequestBody PasswordWrite body) {
    auth.changePassword(userId, body);
    return Map.of("ok", true);
  }

  @GetMapping("/users")
  public List<StaffView> users() {
    return auth.staff();
  }
}
