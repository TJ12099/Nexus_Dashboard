package com.nexus.clienthub.web;

import com.nexus.clienthub.dto.ApiModels.DashboardView;
import com.nexus.clienthub.dto.ApiModels.NotificationView;
import com.nexus.clienthub.dto.ApiModels.ReportView;
import com.nexus.clienthub.service.DashboardService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DashboardController {
  private final DashboardService dashboard;

  public DashboardController(DashboardService dashboard) {
    this.dashboard = dashboard;
  }

  @GetMapping("/health")
  public Map<String, String> health() {
    return Map.of("status", "ok");
  }

  @GetMapping("/dashboard")
  public DashboardView dashboard(@RequestAttribute("userId") Long userId) {
    return dashboard.overview(userId);
  }

  @GetMapping("/reports")
  public ReportView reports() {
    return dashboard.reports();
  }

  @GetMapping("/notifications")
  public java.util.List<NotificationView> notifications() {
    return dashboard.notifications();
  }

  @PostMapping("/notifications/{id}/read")
  public NotificationView read(@PathVariable Long id) {
    return dashboard.markRead(id);
  }
}
