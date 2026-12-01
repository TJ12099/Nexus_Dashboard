package com.nexus.clienthub.service;

import com.nexus.clienthub.dto.ApiModels.ActivityView;
import com.nexus.clienthub.dto.ApiModels.ClientDetail;
import com.nexus.clienthub.dto.ApiModels.ClientView;
import com.nexus.clienthub.dto.Requests.ActivityWrite;
import com.nexus.clienthub.dto.Requests.ClientWrite;
import com.nexus.clienthub.model.Activity;
import com.nexus.clienthub.model.ActivityType;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.ProjectPhase;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.ActivityRepository;
import com.nexus.clienthub.repo.AiRecordRepository;
import com.nexus.clienthub.repo.ClientRepository;
import com.nexus.clienthub.repo.TaskRepository;
import com.nexus.clienthub.repo.UserAccountRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ClientService {
  private final ClientRepository clients;
  private final UserAccountRepository users;
  private final ActivityRepository activities;
  private final TaskRepository tasks;
  private final AiRecordRepository insights;
  private final Mappers mappers;

  public ClientService(
      ClientRepository clients,
      UserAccountRepository users,
      ActivityRepository activities,
      TaskRepository tasks,
      AiRecordRepository insights,
      Mappers mappers) {
    this.clients = clients;
    this.users = users;
    this.activities = activities;
    this.tasks = tasks;
    this.insights = insights;
    this.mappers = mappers;
  }

  @Transactional(readOnly = true)
  public List<ClientView> list(String q, String status, String priority, Long assigneeId) {
    LocalDate today = LocalDate.now();
    String query = q == null ? "" : q.replace("%", "").replace("_", "").trim().toLowerCase(Locale.ENGLISH);
    ClientStatus statusValue = status == null || status.isBlank() ? null : Labels.parseStatus(status);
    PriorityLevel priorityValue = priority == null || priority.isBlank() ? null : Labels.parsePriority(priority);
    return clients.findAll().stream()
        .filter(client -> statusValue == null || client.getStatus() == statusValue)
        .filter(client -> priorityValue == null || client.getPriority() == priorityValue)
        .filter(client -> assigneeId == null || (client.getAssignee() != null && assigneeId.equals(client.getAssignee().getId())))
        .filter(client -> query.isBlank() || contains(client.getOrganisation(), query)
            || contains(client.getContactPerson(), query)
            || contains(client.getIndustry(), query)
            || (client.getAssignee() != null && contains(client.getAssignee().getName(), query)))
        .sorted(Comparator.comparing(Client::getOrganisation, String.CASE_INSENSITIVE_ORDER))
        .map(client -> mappers.client(client, today))
        .toList();
  }

  private boolean contains(String value, String query) {
    return value != null && value.toLowerCase(Locale.ENGLISH).contains(query);
  }

  @Transactional(readOnly = true)
  public ClientDetail detail(Long id) {
    LocalDate today = LocalDate.now();
    Client client = require(id);
    List<TaskItem> open = tasks.findByClientIdOrderByDueDateAsc(id).stream()
        .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
        .toList();
    int recent = (int) activities.findByClientIdAndReportOnlyFalseOrderByOccurredOnDesc(id).stream()
        .filter(activity -> !activity.getOccurredOn().toLocalDate().isBefore(today.minusDays(30)))
        .count();
    AiRules.Result live = AiRules.analyse(client, recent, open, today);
    return new ClientDetail(
        mappers.client(client, today),
        activities.findByClientIdAndReportOnlyFalseOrderByOccurredOnDesc(id).stream().map(mappers::activity).toList(),
        tasks.findByClientIdOrderByDueDateAsc(id).stream().map(task -> mappers.task(task, today)).toList(),
        mappers.live(client, live),
        insights.findByClientIdOrderByCreatedAtDesc(id).stream().map(mappers::saved).toList());
  }

  @Transactional
  public ClientView create(ClientWrite body, Long userId) {
    Client client = new Client();
    client.setCreatedAt(LocalDateTime.now());
    apply(client, body, userId);
    client.setLastInteraction(LocalDate.now());
    client.setClientSince(LocalDate.now());
    if (client.getNextFollowUp() == null) {
      client.setNextFollowUp(LocalDate.now().plusDays(7));
    }
    Client saved = clients.save(client);
    record(saved, users.findById(userId).orElse(null), ActivityType.STATUS_CHANGE, "Client created",
        "Added to the Nexus workspace.", LocalDateTime.now());
    return mappers.client(saved, LocalDate.now());
  }

  @Transactional
  public ClientView update(Long id, ClientWrite body, Long userId) {
    Client client = require(id);
    ClientStatus before = client.getStatus();
    apply(client, body, userId);
    Client saved = clients.save(client);
    if (before != saved.getStatus()) {
      record(saved, users.findById(userId).orElse(null), ActivityType.STATUS_CHANGE, "Status updated",
          "Status changed to " + Labels.status(saved.getStatus()) + ".", LocalDateTime.now());
    }
    return mappers.client(saved, LocalDate.now());
  }

  @Transactional
  public ClientDetail addNote(Long id, String text, Long userId) {
    if (text == null || text.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Write a note before saving.");
    }
    Client client = require(id);
    String clean = text.trim();
    String stamped = LocalDate.now() + " — " + clean;
    client.setNotes(client.getNotes() == null || client.getNotes().isBlank() ? stamped : client.getNotes() + "\n" + stamped);
    client.setUpdatedAt(LocalDateTime.now());
    client.setLastInteraction(LocalDate.now());
    clients.save(client);
    record(client, users.findById(userId).orElse(null), ActivityType.NOTE, "Internal note", clean, LocalDateTime.now());
    return detail(id);
  }

  @Transactional
  public ActivityView addActivity(Long id, ActivityWrite body, Long userId) {
    if (body.title() == null || body.title().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give the activity a title.");
    }
    Client client = require(id);
    ActivityType type = body.type() == null || body.type().isBlank()
        ? ActivityType.NOTE
        : Labels.parseActivity(body.type());
    client.setLastInteraction(LocalDate.now());
    client.setUpdatedAt(LocalDateTime.now());
    clients.save(client);
    Activity activity = record(client, users.findById(userId).orElse(null), type, body.title().trim(),
        body.detail() == null ? "" : body.detail().trim(), LocalDateTime.now());
    return mappers.activity(activity);
  }

  public Client require(Long id) {
    return clients.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found."));
  }

  private void apply(Client client, ClientWrite body, Long userId) {
    if (body.organisation() == null || body.organisation().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client name is required.");
    }
    if (body.contactPerson() == null || body.contactPerson().isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A contact person is required.");
    }
    Long assigneeId = body.assigneeId() == null ? userId : body.assigneeId();
    UserAccount assignee = users.findById(assigneeId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid account lead."));
    client.setOrganisation(body.organisation().trim());
    client.setIndustry(clean(body.industry()));
    client.setContactPerson(body.contactPerson().trim());
    client.setEmail(clean(body.email()));
    client.setPhone(clean(body.phone()));
    client.setAssignee(assignee);
    client.setStatus(body.status() == null || body.status().isBlank() ? ClientStatus.NEW : Labels.parseStatus(body.status()));
    client.setPriority(body.priority() == null || body.priority().isBlank()
        ? PriorityLevel.MEDIUM
        : Labels.parsePriority(body.priority()));
    client.setNextFollowUp(parseDate(body.nextFollowUp()));
    client.setCurrentProject(clean(body.currentProject()));
    client.setPhase(body.phase() == null || body.phase().isBlank() ? ProjectPhase.DISCOVERY : Labels.parsePhase(body.phase()));
    int progress = body.progress() == null ? 0 : Math.max(0, Math.min(100, body.progress()));
    client.setProgress(progress);
    client.setNotes(clean(body.notes()));
    client.setPainPoints(clean(body.painPoints()));
    client.setStakeholders(clean(body.stakeholders()));
    client.setRequirements(clean(body.requirements()));
    client.setTechnicalConstraints(clean(body.technicalConstraints()));
    client.setCompliance(clean(body.compliance()));
    client.setContracts(clean(body.contracts()));
    client.setUpdatedAt(LocalDateTime.now());
  }

  private Activity record(Client client, UserAccount actor, ActivityType type, String title, String detail, LocalDateTime when) {
    Activity activity = new Activity();
    activity.setClient(client);
    activity.setActor(actor);
    activity.setType(type);
    activity.setTitle(title);
    activity.setDetail(detail);
    activity.setOccurredOn(when);
    activity.setReportOnly(false);
    return activities.save(activity);
  }

  private LocalDate parseDate(String raw) {
    if (raw == null || raw.isBlank()) {
      return null;
    }
    try {
      return LocalDate.parse(raw);
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Use a valid follow-up date.");
    }
  }

  private String clean(String value) {
    return value == null ? null : value.trim();
  }
}
