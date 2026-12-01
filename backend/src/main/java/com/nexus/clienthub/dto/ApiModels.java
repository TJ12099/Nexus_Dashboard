package com.nexus.clienthub.dto;

import java.util.List;
import java.util.Map;

public final class ApiModels {
  private ApiModels() {}

  public record UserView(
      Long id,
      String name,
      String email,
      String title,
      String department,
      String phone,
      String initials,
      boolean notifyFollowUps,
      boolean notifyMeetings,
      boolean notifyAi,
      String language,
      String dateFormat) {}

  public record StaffView(Long id, String name, String email, String title, String initials) {}

  public record LoginResponse(String token, UserView user) {}

  public record ClientView(
      Long id,
      String organisation,
      String industry,
      String contactPerson,
      String email,
      String phone,
      Long assigneeId,
      String assigneeName,
      String assigneeInitials,
      String status,
      String priority,
      String lastInteraction,
      String nextFollowUp,
      String clientSince,
      String currentProject,
      String phase,
      int progress,
      String notes,
      String painPoints,
      String stakeholders,
      String requirements,
      String technicalConstraints,
      String compliance,
      String contracts,
      boolean followUpOverdue,
      long daysSinceContact) {}

  public record ActivityView(
      Long id,
      Long clientId,
      String clientName,
      String type,
      String title,
      String detail,
      String occurredOn,
      String actor) {}

  public record TaskView(
      Long id,
      String title,
      Long clientId,
      String clientName,
      Long assigneeId,
      String assigneeName,
      String priority,
      String dueDate,
      String dueTime,
      String status,
      String notes,
      boolean followUp,
      boolean pastDue) {}

  public record NotificationView(
      Long id, String tone, String message, Long clientId, String clientName, boolean read, String createdAt) {}

  public record AiView(
      Long id,
      String tool,
      Long clientId,
      String clientName,
      String summary,
      List<String> bullets,
      List<String> actions,
      String risk,
      String opportunity,
      String source,
      String createdAt) {}

  public record ClientDetail(
      ClientView client,
      List<ActivityView> activities,
      List<TaskView> tasks,
      AiView liveInsight,
      List<AiView> savedInsights) {}

  public record NamedValue(String label, int value) {}

  public record TrendPoint(String label, String caption, int value) {}

  public record InsightLine(String tone, String text, Long clientId) {}

  public record WatchItem(
      Long id,
      String name,
      String industry,
      String assignee,
      String group,
      String metric,
      String tone,
      String detail) {}

  public record PortfolioItem(
      Long id, String name, String industry, String status, String footnote, String initials, String tone) {}

  public record DashboardView(
      String greetingName,
      Map<String, Integer> kpis,
      List<InsightLine> insights,
      List<WatchItem> watchlist,
      List<PortfolioItem> portfolio,
      List<TaskView> upcomingTasks,
      List<ActivityView> recentActivity,
      List<TrendPoint> activityTrend,
      List<NamedValue> statusBreakdown) {}

  public record ReportView(
      int totalClients,
      int activeClients,
      int inactiveClients,
      int atRiskClients,
      int outstandingTasks,
      int overdueFollowUps,
      int followUpCompletion,
      List<NamedValue> statusBreakdown,
      List<TrendPoint> activityTrend,
      List<NamedValue> growth,
      List<ClientView> atRisk) {}
}
