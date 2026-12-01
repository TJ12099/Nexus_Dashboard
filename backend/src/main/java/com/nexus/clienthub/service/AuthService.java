package com.nexus.clienthub.service;

import com.nexus.clienthub.dto.ApiModels.LoginResponse;
import com.nexus.clienthub.dto.ApiModels.StaffView;
import com.nexus.clienthub.dto.ApiModels.UserView;
import com.nexus.clienthub.dto.Requests.PasswordWrite;
import com.nexus.clienthub.dto.Requests.ProfileWrite;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.UserAccountRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
  private final UserAccountRepository users;
  private final TokenService tokens;
  private final Mappers mappers;

  public AuthService(UserAccountRepository users, TokenService tokens, Mappers mappers) {
    this.users = users;
    this.tokens = tokens;
    this.mappers = mappers;
  }

  @Transactional(readOnly = true)
  public LoginResponse login(String email, String password) {
    if (email == null || password == null || email.isBlank() || password.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required.");
    }
    UserAccount account = users.findByEmailIgnoreCase(email.trim())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect."));
    if (!Passwords.matches(password, account.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect.");
    }
    return new LoginResponse(tokens.issue(account.getId()), mappers.user(account));
  }

  @Transactional(readOnly = true)
  public UserView me(Long userId) {
    return mappers.user(require(userId));
  }

  @Transactional(readOnly = true)
  public List<StaffView> staff() {
    return users.findAllByOrderByNameAsc().stream().map(mappers::staff).toList();
  }

  @Transactional
  public UserView update(Long userId, ProfileWrite body) {
    UserAccount account = require(userId);
    if (body.name() == null || body.name().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required.");
    }
    account.setName(body.name().trim());
    account.setPhone(blank(body.phone()));
    account.setTitle(blank(body.title()));
    account.setDepartment(blank(body.department()));
    account.setInitials(initials(account.getName()));
    if (body.notifyFollowUps() != null) {
      account.setNotifyFollowUps(body.notifyFollowUps());
    }
    if (body.notifyMeetings() != null) {
      account.setNotifyMeetings(body.notifyMeetings());
    }
    if (body.notifyAi() != null) {
      account.setNotifyAi(body.notifyAi());
    }
    if (body.language() != null && !body.language().isBlank()) {
      account.setLanguage(body.language().trim());
    }
    if (body.dateFormat() != null && !body.dateFormat().isBlank()) {
      account.setDateFormat(body.dateFormat().trim());
    }
    return mappers.user(users.save(account));
  }

  @Transactional
  public void changePassword(Long userId, PasswordWrite body) {
    UserAccount account = require(userId);
    if (body.current() == null || body.next() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter your current password and a new one.");
    }
    if (!Passwords.matches(body.current(), account.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The current password is incorrect.");
    }
    if (body.next().trim().length() < 6) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use at least 6 characters for the new password.");
    }
    account.setPasswordHash(Passwords.hash(body.next().trim()));
    users.save(account);
  }

  public UserAccount require(Long userId) {
    return users.findById(userId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again."));
  }

  public static String initials(String name) {
    String[] parts = name.trim().split("\\s+");
    String first = parts[0].substring(0, 1);
    String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
    return (first + second).toUpperCase();
  }

  private String blank(String value) {
    return value == null ? null : value.trim();
  }
}
