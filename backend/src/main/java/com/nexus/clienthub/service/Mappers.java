package com.nexus.clienthub.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.clienthub.dto.ApiModels.ActivityView;
import com.nexus.clienthub.dto.ApiModels.AiView;
import com.nexus.clienthub.dto.ApiModels.ClientView;
import com.nexus.clienthub.dto.ApiModels.NotificationView;
import com.nexus.clienthub.dto.ApiModels.StaffView;
import com.nexus.clienthub.dto.ApiModels.TaskView;
import com.nexus.clienthub.dto.ApiModels.UserView;
import com.nexus.clienthub.model.Activity;
import com.nexus.clienthub.model.AiRecord;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.Notification;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class Mappers {
  private static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
  private static final DateTimeFormatter ISO_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
  private final ObjectMapper json;

  public Mappers(ObjectMapper json) {
    this.json = json;
  }

  public UserView user(UserAccount account) {
    return new UserView(
        account.getId(),
        account.getName(),
        account.getEmail(),
        account.getTitle(),
        account.getDepartment(),
        account.getPhone(),
        account.getInitials(),
        account.isNotifyFollowUps(),
        account.isNotifyMeetings(),
        account.isNotifyAi(),
        account.getLanguage(),
        account.getDateFormat());
  }

  public StaffView staff(UserAccount account) {
    return new StaffView(
        account.getId(), account.getName(), account.getEmail(), account.getTitle(), account.getInitials());
  }

  public ClientView client(Client client, LocalDate today) {
    boolean overdue = client.getNextFollowUp() != null
        && client.getNextFollowUp().isBefore(today)
        && client.getStatus() != ClientStatus.COMPLETED
        && client.getStatus() != ClientStatus.INACTIVE;
    long days = client.getLastInteraction() == null
        ? 0
        : Math.max(0, ChronoUnit.DAYS.between(client.getLastInteraction(), today));
    UserAccount assignee = client.getAssignee();
    return new ClientView(
        client.getId(),
        client.getOrganisation(),
        client.getIndustry(),
        client.getContactPerson(),
        client.getEmail(),
        client.getPhone(),
        assignee == null ? null : assignee.getId(),
        assignee == null ? "Unassigned" : assignee.getName(),
        assignee == null ? "?" : assignee.getInitials(),
        Labels.status(client.getStatus()),
        Labels.priority(client.getPriority()),
        date(client.getLastInteraction()),
        date(client.getNextFollowUp()),
        date(client.getClientSince()),
        client.getCurrentProject(),
        client.getPhase() == null ? null : Labels.phase(client.getPhase()),
        client.getProgress() == null ? 0 : client.getProgress(),
        client.getNotes(),
        client.getPainPoints(),
        client.getStakeholders(),
        client.getRequirements(),
        client.getTechnicalConstraints(),
        client.getCompliance(),
        client.getContracts(),
        overdue,
        days);
  }

  public ActivityView activity(Activity activity) {
    return new ActivityView(
        activity.getId(),
        activity.getClient() == null ? null : activity.getClient().getId(),
        activity.getClient() == null ? null : activity.getClient().getOrganisation(),
        Labels.activity(activity.getType()),
        activity.getTitle(),
        activity.getDetail(),
        activity.getOccurredOn() == null ? null : ISO_TIME.format(activity.getOccurredOn()),
        activity.getActor() == null ? null : activity.getActor().getName());
  }

  public TaskView task(TaskItem task, LocalDate today) {
    boolean pastDue = task.getDueDate() != null
        && task.getDueDate().isBefore(today)
        && task.getStatus() != TaskStatus.COMPLETED;
    return new TaskView(
        task.getId(),
        task.getTitle(),
        task.getClient() == null ? null : task.getClient().getId(),
        task.getClient() == null ? null : task.getClient().getOrganisation(),
        task.getAssignee() == null ? null : task.getAssignee().getId(),
        task.getAssignee() == null ? "Unassigned" : task.getAssignee().getName(),
        Labels.priority(task.getPriority()),
        date(task.getDueDate()),
        task.getDueTime(),
        Labels.task(task.getStatus()),
        task.getNotes(),
        task.isFollowUp(),
        pastDue);
  }

  public NotificationView notification(Notification notification) {
    return new NotificationView(
        notification.getId(),
        notification.getTone(),
        notification.getMessage(),
        notification.getClient() == null ? null : notification.getClient().getId(),
        notification.getClient() == null ? null : notification.getClient().getOrganisation(),
        notification.isRead(),
        notification.getCreatedAt() == null ? null : ISO_TIME.format(notification.getCreatedAt()));
  }

  public AiView live(Client client, AiRules.Result result) {
    return new AiView(
        null,
        "Client Summary",
        client.getId(),
        client.getOrganisation(),
        result.summary(),
        result.bullets(),
        result.actions(),
        result.risk(),
        result.opportunity(),
        "Live",
        null);
  }

  public AiView saved(AiRecord record) {
    try {
      JsonNode node = json.readTree(record.getPayload());
      return new AiView(
          record.getId(),
          record.getTool(),
          record.getClient() == null ? null : record.getClient().getId(),
          record.getClient() == null ? null : record.getClient().getOrganisation(),
          text(node, "summary"),
          list(node, "bullets"),
          list(node, "actions"),
          text(node, "risk"),
          text(node, "opportunity"),
          text(node, "source"),
          record.getCreatedAt() == null ? null : ISO_TIME.format(record.getCreatedAt()));
    } catch (Exception ex) {
      return new AiView(
          record.getId(),
          record.getTool(),
          record.getClient() == null ? null : record.getClient().getId(),
          record.getClient() == null ? null : record.getClient().getOrganisation(),
          "This insight could not be read.",
          List.of(),
          List.of(),
          null,
          null,
          null,
          record.getCreatedAt() == null ? null : ISO_TIME.format(record.getCreatedAt()));
    }
  }

  private String date(LocalDate value) {
    return value == null ? null : ISO_DATE.format(value);
  }

  private String text(JsonNode node, String field) {
    JsonNode value = node.get(field);
    if (value == null || value.isNull()) {
      return null;
    }
    String raw = value.asText();
    return raw.isBlank() ? null : raw;
  }

  private List<String> list(JsonNode node, String field) {
    JsonNode value = node.get(field);
    List<String> items = new ArrayList<>();
    if (value != null && value.isArray()) {
      value.forEach(item -> items.add(item.asText()));
    }
    return items;
  }
}
