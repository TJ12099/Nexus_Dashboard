package com.nexus.clienthub.service;

import com.nexus.clienthub.model.ActivityType;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.ProjectPhase;
import com.nexus.clienthub.model.TaskStatus;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Labels {
  private Labels() {}

  public static String status(ClientStatus value) {
    return switch (value) {
      case NEW -> "New";
      case ACTIVE -> "Active";
      case PENDING -> "Pending";
      case AT_RISK -> "At Risk";
      case COMPLETED -> "Completed";
      case INACTIVE -> "Inactive";
    };
  }

  public static String priority(PriorityLevel value) {
    return switch (value) {
      case LOW -> "Low";
      case MEDIUM -> "Medium";
      case HIGH -> "High";
    };
  }

  public static String phase(ProjectPhase value) {
    return switch (value) {
      case DISCOVERY -> "Discovery";
      case PLANNING -> "Planning";
      case DEVELOPMENT -> "Development";
      case IMPLEMENTATION -> "Implementation";
      case COMPLETED -> "Completed";
      case ON_HOLD -> "On Hold";
    };
  }

  public static String task(TaskStatus value) {
    return switch (value) {
      case TODO -> "To Do";
      case IN_PROGRESS -> "In Progress";
      case COMPLETED -> "Completed";
      case OVERDUE -> "Overdue";
    };
  }

  public static String activity(ActivityType value) {
    return switch (value) {
      case MEETING -> "Meeting";
      case CALL -> "Call";
      case EMAIL -> "Email";
      case PROPOSAL -> "Proposal";
      case FOLLOW_UP -> "Follow-up";
      case NOTE -> "Note";
      case TASK -> "Task";
      case STATUS_CHANGE -> "Status change";
    };
  }

  public static ClientStatus parseStatus(String raw) {
    return parse(ClientStatus.class, raw, "status");
  }

  public static PriorityLevel parsePriority(String raw) {
    return parse(PriorityLevel.class, raw, "priority");
  }

  public static ProjectPhase parsePhase(String raw) {
    return parse(ProjectPhase.class, raw, "phase");
  }

  public static TaskStatus parseTask(String raw) {
    return parse(TaskStatus.class, raw, "task status");
  }

  public static ActivityType parseActivity(String raw) {
    return parse(ActivityType.class, raw, "activity type");
  }

  private static <E extends Enum<E>> E parse(Class<E> type, String raw, String label) {
    if (raw == null || raw.isBlank()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A " + label + " is required.");
    }
    String key = raw.trim().toUpperCase(Locale.ENGLISH).replace('-', '_').replace(' ', '_');
    if ("ATRISK".equals(key)) {
      key = "AT_RISK";
    }
    try {
      return Enum.valueOf(type, key);
    } catch (IllegalArgumentException ex) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown " + label + ".");
    }
  }
}
