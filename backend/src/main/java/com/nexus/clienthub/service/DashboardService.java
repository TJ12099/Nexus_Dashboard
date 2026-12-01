package com.nexus.clienthub.service;

import com.nexus.clienthub.dto.ApiModels.ActivityView;
import com.nexus.clienthub.dto.ApiModels.ClientView;
import com.nexus.clienthub.dto.ApiModels.DashboardView;
import com.nexus.clienthub.dto.ApiModels.InsightLine;
import com.nexus.clienthub.dto.ApiModels.NamedValue;
import com.nexus.clienthub.dto.ApiModels.NotificationView;
import com.nexus.clienthub.dto.ApiModels.PortfolioItem;
import com.nexus.clienthub.dto.ApiModels.ReportView;
import com.nexus.clienthub.dto.ApiModels.TaskView;
import com.nexus.clienthub.dto.ApiModels.TrendPoint;
import com.nexus.clienthub.dto.ApiModels.WatchItem;
import com.nexus.clienthub.model.Activity;
import com.nexus.clienthub.model.ActivityType;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.Notification;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.ActivityRepository;
import com.nexus.clienthub.repo.ClientRepository;
import com.nexus.clienthub.repo.NotificationRepository;
import com.nexus.clienthub.repo.TaskRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardService {
  private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);
  private static final DateTimeFormatter MONTH_YEAR = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

  private final ClientRepository clients;
  private final TaskRepository tasks;
  private final ActivityRepository activities;
  private final NotificationRepository notifications;
  private final AuthService auth;
  private final Mappers mappers;

  public DashboardService(
      ClientRepository clients,
      TaskRepository tasks,
      ActivityRepository activities,
      NotificationRepository notifications,
      AuthService auth,
      Mappers mappers) {
    this.clients = clients;
    this.tasks = tasks;
    this.activities = activities;
    this.notifications = notifications;
    this.auth = auth;
    this.mappers = mappers;
  }

  @Transactional(readOnly = true)
  public DashboardView overview(Long userId) {
    UserAccount user = auth.require(userId);
    LocalDate today = LocalDate.now();
    LocalDateTime now = LocalDateTime.now();
    List<Client> allClients = clients.findAll();
    List<TaskItem> allTasks = tasks.findAll();
    List<Activity> allActivities = activities.findAll();

    Map<String, Integer> kpis = new LinkedHashMap<>();
    kpis.put("totalClients", allClients.size());
    kpis.put("activeClients", countStatus(allClients, ClientStatus.ACTIVE));
    kpis.put("atRiskClients", countStatus(allClients, ClientStatus.AT_RISK));
    kpis.put("pendingFollowUps", (int) allClients.stream().filter(client -> overdue(client, today)).count());
    kpis.put("outstandingTasks", (int) allTasks.stream().filter(task -> task.getStatus() != TaskStatus.COMPLETED).count());
    kpis.put("upcomingMeetings", (int) allActivities.stream()
        .filter(activity -> !activity.isReportOnly()
            && activity.getType() == ActivityType.MEETING
            && activity.getOccurredOn() != null
            && activity.getOccurredOn().isAfter(now)
            && activity.getOccurredOn().isBefore(now.plusDays(14)))
        .count());

    List<TaskView> upcoming = allTasks.stream()
        .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
        .sorted(Comparator.comparing(task -> task.getDueDate() == null ? LocalDate.MAX : task.getDueDate()))
        .limit(5)
        .map(task -> mappers.task(task, today))
        .toList();

    List<ActivityView> recent = allActivities.stream()
        .filter(activity -> !activity.isReportOnly()
            && activity.getOccurredOn() != null
            && !activity.getOccurredOn().isAfter(now))
        .sorted(Comparator.comparing(Activity::getOccurredOn).reversed())
        .limit(6)
        .map(mappers::activity)
        .toList();

    String first = user.getName().split("\\s+")[0];
    return new DashboardView(
        first,
        kpis,
        insights(allClients),
        watchlist(allClients, today),
        portfolio(allClients, today),
        upcoming,
        recent,
        trend(allActivities),
        statusBreakdown(allClients));
  }

  @Transactional(readOnly = true)
  public ReportView reports() {
    LocalDate today = LocalDate.now();
    List<Client> allClients = clients.findAll();
    List<TaskItem> allTasks = tasks.findAll();
    List<TaskItem> followUps = allTasks.stream().filter(TaskItem::isFollowUp).toList();
    long done = followUps.stream().filter(task -> task.getStatus() == TaskStatus.COMPLETED).count();
    int rate = followUps.isEmpty() ? 100 : (int) Math.round(done * 100.0 / followUps.size());
    List<ClientView> attention = allClients.stream()
        .filter(client -> client.getStatus() == ClientStatus.AT_RISK || overdue(client, today))
        .sorted(Comparator.comparing(Client::getOrganisation))
        .map(client -> mappers.client(client, today))
        .toList();
    return new ReportView(
        allClients.size(),
        countStatus(allClients, ClientStatus.ACTIVE),
        countStatus(allClients, ClientStatus.INACTIVE),
        countStatus(allClients, ClientStatus.AT_RISK),
        (int) allTasks.stream().filter(task -> task.getStatus() != TaskStatus.COMPLETED).count(),
        (int) allClients.stream().filter(client -> overdue(client, today)).count(),
        rate,
        statusBreakdown(allClients),
        trend(activities.findAll()),
        growth(allClients),
        attention);
  }

  @Transactional(readOnly = true)
  public List<NotificationView> notifications() {
    return notifications.findAllByOrderByCreatedAtDesc().stream().map(mappers::notification).toList();
  }

  @Transactional
  public NotificationView markRead(Long id) {
    Notification notification = notifications.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found."));
    notification.setRead(true);
    return mappers.notification(notifications.save(notification));
  }

  private List<InsightLine> insights(List<Client> allClients) {
    List<InsightLine> lines = new ArrayList<>();
    LocalDate today = LocalDate.now();
    long follow = allClients.stream()
        .filter(client -> client.getStatus() != ClientStatus.COMPLETED && client.getStatus() != ClientStatus.INACTIVE)
        .filter(client -> overdue(client, today) || silence(client, today) >= 10)
        .count();
    if (follow > 0) {
      lines.add(new InsightLine(
          "warn",
          follow + (follow == 1 ? " client requires follow-up" : " clients require follow-up"),
          null));
    }
    allClients.stream()
        .filter(client -> contains(client.getNotes(), "decreased") || contains(client.getNotes(), "slowed"))
        .findFirst()
        .ifPresent(client -> lines.add(new InsightLine(
            "warn", client.getOrganisation() + " engagement has decreased", client.getId())));
    long opportunities = allClients.stream()
        .filter(client -> AiRules.opportunity(client) != null && client.getPriority() == PriorityLevel.HIGH)
        .count();
    if (opportunities > 0) {
      lines.add(new InsightLine(
          "good",
          opportunities + (opportunities == 1 ? " high-priority opportunity identified" : " high-priority opportunities identified"),
          null));
    }
    allClients.stream()
        .filter(client -> client.getStatus() == ClientStatus.AT_RISK)
        .limit(2)
        .forEach(client -> lines.add(new InsightLine("warn", "Client at risk — " + client.getOrganisation(), client.getId())));
    return lines;
  }

  private List<WatchItem> watchlist(List<Client> allClients, LocalDate today) {
    List<WatchItem> items = new ArrayList<>();
    for (Client client : allClients) {
      if (client.getStatus() == ClientStatus.COMPLETED || client.getStatus() == ClientStatus.INACTIVE) {
        continue;
      }
      boolean late = overdue(client, today);
      long days = silence(client, today);
      String opportunity = AiRules.opportunity(client);
      String metric = late ? "Overdue" : days + "d";
      String tone = late || days >= 10 ? "bad" : days <= 2 ? "good" : "mid";
      String detail = (client.getIndustry() == null ? "Client" : client.getIndustry())
          + " · "
          + (client.getAssignee() == null ? "Unassigned" : client.getAssignee().getName());
      if (late || client.getStatus() == ClientStatus.AT_RISK || client.getPriority() == PriorityLevel.HIGH) {
        items.add(item(client, "urgent", metric, tone, detail));
      }
      if (client.getStatus() == ClientStatus.AT_RISK) {
        items.add(item(client, "risk", metric, "bad", detail));
      }
      if (opportunity != null && (client.getPriority() == PriorityLevel.HIGH || client.getStatus() == ClientStatus.PENDING)) {
        items.add(item(client, "opportunity", "Offer", "good", detail));
      }
    }
    return items;
  }

  private WatchItem item(Client client, String group, String metric, String tone, String detail) {
    return new WatchItem(
        client.getId(), client.getOrganisation(), client.getIndustry(),
        client.getAssignee() == null ? "Unassigned" : client.getAssignee().getName(),
        group, metric, tone, detail);
  }

  private List<PortfolioItem> portfolio(List<Client> allClients, LocalDate today) {
    return allClients.stream()
        .filter(client -> client.getStatus() != ClientStatus.COMPLETED && client.getStatus() != ClientStatus.INACTIVE)
        .sorted(Comparator
            .comparing((Client client) -> client.getStatus() != ClientStatus.AT_RISK)
            .thenComparing(client -> client.getPriority() != PriorityLevel.HIGH)
            .thenComparing(Client::getOrganisation))
        .limit(4)
        .map(client -> {
          boolean late = overdue(client, today);
          String footnote;
          String tone;
          if (late) {
            footnote = "Follow-up overdue";
            tone = "bad";
          } else if (client.getStatus() == ClientStatus.AT_RISK) {
            footnote = "Needs attention";
            tone = "bad";
          } else if (AiRules.opportunity(client) != null) {
            footnote = "Opportunity open";
            tone = "good";
          } else {
            footnote = client.getPhase() == null ? "In progress" : Labels.phase(client.getPhase());
            tone = "mid";
          }
          return new PortfolioItem(
              client.getId(),
              client.getOrganisation(),
              client.getIndustry(),
              Labels.status(client.getStatus()),
              footnote,
              AuthService.initials(client.getOrganisation()),
              tone);
        })
        .toList();
  }

  private List<TrendPoint> trend(List<Activity> allActivities) {
    List<TrendPoint> points = new ArrayList<>();
    YearMonth start = YearMonth.now().minusMonths(11);
    for (int index = 0; index < 12; index++) {
      YearMonth month = start.plusMonths(index);
      int value = (int) allActivities.stream()
          .filter(activity -> activity.getOccurredOn() != null
              && YearMonth.from(activity.getOccurredOn()).equals(month))
          .count();
      points.add(new TrendPoint(MONTH.format(month), MONTH_YEAR.format(month), value));
    }
    return points;
  }

  private List<NamedValue> growth(List<Client> allClients) {
    List<NamedValue> points = new ArrayList<>();
    YearMonth start = YearMonth.now().minusMonths(5);
    for (int index = 0; index < 6; index++) {
      YearMonth month = start.plusMonths(index);
      int value = (int) allClients.stream()
          .filter(client -> client.getClientSince() != null && YearMonth.from(client.getClientSince()).equals(month))
          .count();
      points.add(new NamedValue(MONTH.format(month), value));
    }
    return points;
  }

  private List<NamedValue> statusBreakdown(List<Client> allClients) {
    List<NamedValue> rows = new ArrayList<>();
    for (ClientStatus status : List.of(
        ClientStatus.ACTIVE, ClientStatus.PENDING, ClientStatus.AT_RISK,
        ClientStatus.NEW, ClientStatus.COMPLETED, ClientStatus.INACTIVE)) {
      rows.add(new NamedValue(Labels.status(status), countStatus(allClients, status)));
    }
    return rows;
  }

  private int countStatus(List<Client> allClients, ClientStatus status) {
    return (int) allClients.stream().filter(client -> client.getStatus() == status).count();
  }

  private boolean overdue(Client client, LocalDate today) {
    return client.getNextFollowUp() != null
        && client.getNextFollowUp().isBefore(today)
        && client.getStatus() != ClientStatus.COMPLETED
        && client.getStatus() != ClientStatus.INACTIVE;
  }

  private long silence(Client client, LocalDate today) {
    if (client.getLastInteraction() == null) {
      return 0;
    }
    return Math.max(0, ChronoUnit.DAYS.between(client.getLastInteraction(), today));
  }

  private boolean contains(String value, String needle) {
    return value != null && value.toLowerCase(Locale.ENGLISH).contains(needle);
  }
}
