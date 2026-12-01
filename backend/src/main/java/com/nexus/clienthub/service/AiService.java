package com.nexus.clienthub.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexus.clienthub.dto.ApiModels.AiView;
import com.nexus.clienthub.model.AiRecord;
import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import com.nexus.clienthub.model.UserAccount;
import com.nexus.clienthub.repo.ActivityRepository;
import com.nexus.clienthub.repo.AiRecordRepository;
import com.nexus.clienthub.repo.TaskRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AiService {
  private final ClientService clients;
  private final ActivityRepository activities;
  private final TaskRepository tasks;
  private final AiRecordRepository records;
  private final AuthService auth;
  private final Mappers mappers;
  private final ObjectMapper json;

  public AiService(
      ClientService clients,
      ActivityRepository activities,
      TaskRepository tasks,
      AiRecordRepository records,
      AuthService auth,
      Mappers mappers,
      ObjectMapper json) {
    this.clients = clients;
    this.activities = activities;
    this.tasks = tasks;
    this.records = records;
    this.auth = auth;
    this.mappers = mappers;
    this.json = json;
  }

  @Transactional
  public AiView summary(Long clientId, Long userId) {
    return save(clientId, userId, "Client Summary", analyse(clientId), "Client profile");
  }

  @Transactional
  public AiView followUp(Long clientId, Long userId) {
    AiRules.Result base = analyse(clientId);
    String headline = base.actions().isEmpty() ? base.summary() : base.actions().get(0);
    AiRules.Result shaped = new AiRules.Result(headline, base.bullets(), base.actions(), base.risk(), base.opportunity());
    return save(clientId, userId, "Follow-up Check", shaped, "Follow-up rules");
  }

  @Transactional
  public AiView actions(Long clientId, Long userId) {
    AiRules.Result base = analyse(clientId);
    String headline = "Suggested actions for " + clients.require(clientId).getOrganisation();
    AiRules.Result shaped = new AiRules.Result(headline, base.actions(), base.actions(), base.risk(), base.opportunity());
    return save(clientId, userId, "Action Suggestions", shaped, "Open work and activity");
  }

  @Transactional
  public AiView opportunities(Long clientId, Long userId) {
    Client client = clients.require(clientId);
    AiRules.Result base = analyse(clientId);
    String headline = base.opportunity() == null
        ? "No new opportunity is evident from the current notes. A short check-in is still worthwhile."
        : base.opportunity();
    AiRules.Result shaped = new AiRules.Result(headline, base.bullets(), base.actions(), base.risk(), base.opportunity());
    return save(client.getId(), userId, "Opportunity Detection", shaped, "Notes and pain points");
  }

  @Transactional
  public AiView meeting(Long clientId, String notes, Long userId) {
    Client client = clients.require(clientId);
    if (notes != null && notes.length() > 5000) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Keep meeting notes under 5000 characters.");
    }
    AiRules.Result result = AiRules.meeting(client.getOrganisation(), notes);
    return save(clientId, userId, "Meeting Summary", result, "Meeting notes");
  }

  @Transactional(readOnly = true)
  public List<AiView> history() {
    return records.findTop30ByOrderByCreatedAtDesc().stream().map(mappers::saved).toList();
  }

  private AiRules.Result analyse(Long clientId) {
    Client client = clients.require(clientId);
    LocalDate today = LocalDate.now();
    List<TaskItem> open = tasks.findByClientIdOrderByDueDateAsc(clientId).stream()
        .filter(task -> task.getStatus() != TaskStatus.COMPLETED)
        .toList();
    int recent = (int) activities.findByClientIdAndReportOnlyFalseOrderByOccurredOnDesc(clientId).stream()
        .filter(activity -> activity.getOccurredOn() != null
            && !activity.getOccurredOn().toLocalDate().isBefore(today.minusDays(30)))
        .count();
    return AiRules.analyse(client, recent, open, today);
  }

  private AiView save(Long clientId, Long userId, String tool, AiRules.Result result, String source) {
    Client client = clients.require(clientId);
    UserAccount author = auth.require(userId);
    try {
      Map<String, Object> payload = new LinkedHashMap<>();
      payload.put("summary", result.summary());
      payload.put("bullets", result.bullets());
      payload.put("actions", result.actions());
      payload.put("risk", result.risk());
      payload.put("opportunity", result.opportunity());
      payload.put("source", source);
      AiRecord record = new AiRecord();
      record.setClient(client);
      record.setAuthor(author);
      record.setTool(tool);
      record.setPayload(json.writeValueAsString(payload));
      record.setCreatedAt(LocalDateTime.now());
      return mappers.saved(records.save(record));
    } catch (ResponseStatusException ex) {
      throw ex;
    } catch (Exception ex) {
      throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "The insight could not be saved.");
    }
  }
}
