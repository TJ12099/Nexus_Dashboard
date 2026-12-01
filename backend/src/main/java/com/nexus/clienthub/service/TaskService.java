package com.nexus.clienthub.service;

import com.nexus.clienthub.dto.ApiModels.TaskView;
import com.nexus.clienthub.dto.Requests.TaskPatch;
import com.nexus.clienthub.dto.Requests.TaskWrite;
import com.nexus.clienthub.model.Activity;
import com.nexus.clienthub.model.ActivityType;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.Notification;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.ActivityRepository;
import com.nexus.clienthub.repo.NotificationRepository;
import com.nexus.clienthub.repo.TaskRepository;
import com.nexus.clienthub.repo.UserAccountRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TaskService {
  private final TaskRepository tasks;
  private final UserAccountRepository users;
  private final ActivityRepository activities;
  private final NotificationRepository notifications;
  private final ClientService clients;
  private final Mappers mappers;

  public TaskService(
      TaskRepository tasks,
      UserAccountRepository users,
      ActivityRepository activities,
      NotificationRepository notifications,
      ClientService clients,
      Mappers mappers) {
    this.tasks = tasks;
    this.users = users;
    this.activities = activities;
    this.notifications = notifications;
    this.clients = clients;
    this.mappers = mappers;
  }

  @Transactional(readOnly = true)
  public List<TaskView> list(String status, String priority, Long assigneeId, Long clientId) {
    LocalDate today = LocalDate.now();
    TaskStatus statusValue = status == null || status.isBlank() ? null : Labels.parseTask(status);
    PriorityLevel priorityValue = priority == null || priority.isBlank() ? null : Labels.parsePriority(priority);
    return tasks.findAllByOrderByDueDateAsc().stream()
        .filter(task -> clientId == null || (task.getClient() != null && clientId.equals(task.getClient().getId())))
        .filter(task -> assigneeId == null || (task.getAssignee() != null && assigneeId.equals(task.getAssignee().getId())))
        .filter(task -> statusValue == null || task.getStatus() == statusValue)
        .filter(task -> priorityValue == null || task.getPriority() == priorityValue)
        .sorted(Comparator
            .comparing((TaskItem task) -> task.getStatus() == TaskStatus.COMPLETED)
            .thenComparing(task -> task.getDueDate() == null ? LocalDate.MAX : task.getDueDate()))
        .map(task -> mappers.task(task, today))
        .toList();
  }

  @Transactional
  public TaskView create(TaskWrite body, Long userId) {
    if (body.title() == null || body.title().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give the task a title.");
    }
    if (body.clientId() == null) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a client for this task.");
    }
    Client client = clients.require(body.clientId());
    Long assigneeId = body.assigneeId() == null ? userId : body.assigneeId();
    UserAccount assignee = users.findById(assigneeId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid assignee."));
    TaskItem task = new TaskItem();
    task.setTitle(body.title().trim());
    task.setClient(client);
    task.setAssignee(assignee);
    task.setPriority(body.priority() == null || body.priority().isBlank()
        ? PriorityLevel.MEDIUM
        : Labels.parsePriority(body.priority()));
    task.setDueDate(parseDue(body.dueDate()));
    task.setDueTime(body.dueTime());
    task.setStatus(body.status() == null || body.status().isBlank() ? TaskStatus.TODO : Labels.parseTask(body.status()));
    task.setNotes(body.notes());
    task.setFollowUp(body.followUp() == null || body.followUp());
    task.setCreatedAt(LocalDateTime.now());
    TaskItem saved = tasks.save(task);

    Activity activity = new Activity();
    activity.setClient(client);
    activity.setActor(users.findById(userId).orElse(assignee));
    activity.setType(ActivityType.TASK);
    activity.setTitle("Task created");
    activity.setDetail(saved.getTitle());
    activity.setOccurredOn(LocalDateTime.now());
    activities.save(activity);

    Notification notification = new Notification();
    notification.setTone("info");
    notification.setMessage("Task added — " + client.getOrganisation());
    notification.setClient(client);
    notification.setRead(false);
    notification.setCreatedAt(LocalDateTime.now());
    notifications.save(notification);

    return mappers.task(saved, LocalDate.now());
  }

  private LocalDate parseDue(String raw) {
    if (raw == null || raw.isBlank()) {
      return LocalDate.now().plusDays(3);
    }
    try {
      return LocalDate.parse(raw);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a valid due date.");
    }
  }

  @Transactional
  public TaskView update(Long id, TaskPatch body) {
    TaskItem task = tasks.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found."));
    if (body.status() != null && !body.status().isBlank()) {
      task.setStatus(Labels.parseTask(body.status()));
    }
    if (body.priority() != null && !body.priority().isBlank()) {
      task.setPriority(Labels.parsePriority(body.priority()));
    }
    if (body.notes() != null) {
      task.setNotes(body.notes());
    }
    TaskItem saved = tasks.save(task);
    if (saved.getStatus() == TaskStatus.COMPLETED && saved.getClient() != null) {
      Notification notification = new Notification();
      notification.setTone("success");
      notification.setMessage("Task completed — " + saved.getClient().getOrganisation());
      notification.setClient(saved.getClient());
      notification.setRead(false);
      notification.setCreatedAt(LocalDateTime.now());
      notifications.save(notification);
    }
    return mappers.task(saved, LocalDate.now());
  }
}
