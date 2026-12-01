package com.nexus.clienthub.service;

import com.nexus.clienthub.model.Client;
import com.nexus.clienthub.model.ClientStatus;
import com.nexus.clienthub.model.PriorityLevel;
import com.nexus.clienthub.model.TaskItem;
import com.nexus.clienthub.model.TaskStatus;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class AiRules {
  private static final DateTimeFormatter DAY =
      DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

  private AiRules() {}

  public record Result(
      String summary, List<String> bullets, List<String> actions, String risk, String opportunity) {}

  public static Result analyse(Client client, int recentInteractions, List<TaskItem> openTasks, LocalDate today) {
    long days = client.getLastInteraction() == null
        ? 99
        : Math.max(0, ChronoUnit.DAYS.between(client.getLastInteraction(), today));
    boolean overdue = client.getNextFollowUp() != null && client.getNextFollowUp().isBefore(today);
    String name = client.getOrganisation();

    StringBuilder summary = new StringBuilder();
    summary.append(name)
        .append(" has had ")
        .append(recentInteractions)
        .append(recentInteractions == 1 ? " interaction" : " interactions")
        .append(" in the past month. ");
    if (present(client.getCurrentProject())) {
      summary.append("The current engagement is ").append(client.getCurrentProject());
      if (client.getPhase() != null) {
        summary.append(" (").append(Labels.phase(client.getPhase()));
        summary.append(", ").append(client.getProgress() == null ? 0 : client.getProgress()).append("%)");
      }
      summary.append(". ");
    }
    if (client.getStatus() == ClientStatus.AT_RISK) {
      summary.append("The account is marked at risk. ");
    }
    if (days >= 10) {
      summary.append("No client interaction has been recorded for ").append(days).append(" days. ");
    } else if (client.getLastInteraction() != null) {
      summary.append("The latest interaction was on ").append(DAY.format(client.getLastInteraction())).append(". ");
    }
    if (overdue) {
      summary.append("The follow-up scheduled for ")
          .append(DAY.format(client.getNextFollowUp()))
          .append(" is overdue.");
    } else if (present(client.getNotes()) && client.getNotes().toLowerCase(Locale.ENGLISH).contains("proposal")) {
      summary.append("The client is currently evaluating a proposal and needs a follow-up.");
    }

    List<String> bullets = new ArrayList<>();
    bullets.add("Status: " + Labels.status(client.getStatus()) + " · Priority: " + Labels.priority(client.getPriority()));
    if (client.getAssignee() != null) {
      bullets.add("Account lead: " + client.getAssignee().getName());
    }
    if (days >= 10) {
      bullets.add("Silence period: " + days + " days since last contact");
    }
    if (overdue) {
      bullets.add("Follow-up overdue since " + DAY.format(client.getNextFollowUp()));
    }
    long open = openTasks == null ? 0 : openTasks.stream().filter(task -> task.getStatus() != TaskStatus.COMPLETED).count();
    if (open > 0) {
      bullets.add(open + (open == 1 ? " open task" : " open tasks"));
    }

    List<String> actions = new ArrayList<>();
    if (overdue) {
      actions.add("Follow up with " + name + " — the scheduled follow-up is overdue.");
    } else if (days >= 10) {
      actions.add("Follow up with " + name + " — no client interaction recorded for " + days + " days.");
    }
    if (client.getStatus() == ClientStatus.AT_RISK) {
      actions.add("Hold a recovery conversation and confirm whether the engagement is still active.");
    }
    boolean proposal = contains(client.getCurrentProject(), "proposal")
        || contains(client.getNotes(), "proposal")
        || (openTasks != null && openTasks.stream().anyMatch(task -> contains(task.getTitle(), "proposal")));
    if (proposal) {
      actions.add("Finalise the proposal and book time to walk the client through it.");
    }
    if (client.getStatus() == ClientStatus.NEW) {
      actions.add("Schedule an introductory working session and capture the first requirements.");
    }
    if (actions.isEmpty() && client.getNextFollowUp() != null) {
      actions.add("Keep the next touchpoint on " + DAY.format(client.getNextFollowUp()) + ".");
    }
    if (actions.isEmpty()) {
      actions.add("Log the next planned interaction so the account stays visible.");
    }

    return new Result(summary.toString().trim(), bullets, actions, risk(client, overdue, days), opportunity(client));
  }

  public static Result meeting(String organisation, String notes) {
    String clean = notes == null ? "" : notes.trim();
    if (clean.isBlank()) {
      return new Result("Add meeting notes to generate a summary.", List.of(), List.of(), null, null);
    }
    String[] parts = clean.split("(?<=[.!?])\\s+|\\n+");
    List<String> bullets = new ArrayList<>();
    List<String> actions = new ArrayList<>();
    for (String raw : parts) {
      String line = raw.trim().replaceAll("^[-•*]\\s*", "");
      if (line.isBlank()) {
        continue;
      }
      String lower = line.toLowerCase(Locale.ENGLISH);
      boolean action = lower.matches("^(prepare|schedule|send|assign|follow|book|confirm|draft|share|review|update|finalise|finalize).*")
          || lower.contains("follow-up")
          || lower.contains("follow up")
          || lower.contains("requested")
          || lower.contains("need to")
          || lower.contains("action required");
      String tidy = line.endsWith(".") ? line.substring(0, line.length() - 1) : line;
      if (action) {
        actions.add(capitalize(tidy));
      } else if (bullets.size() < 6) {
        bullets.add(line.endsWith(".") ? line : line + ".");
      }
    }
    if (bullets.isEmpty()) {
      bullets.add("Meeting notes were captured for " + organisation + ".");
    }
    if (actions.isEmpty()) {
      actions.add("Confirm next steps with " + organisation + ".");
    }
    String summary = organisation + ": " + bullets.get(0);
    return new Result(summary, bullets, actions, null, null);
  }

  public static String opportunity(Client client) {
    String blob = (text(client.getPainPoints()) + " " + text(client.getNotes()) + " "
        + text(client.getRequirements()) + " " + text(client.getCurrentProject()))
        .toLowerCase(Locale.ENGLISH);
    if (blob.contains("compliance") || blob.contains("popia") || blob.contains("regulatory")) {
      return "Compliance pressure is part of this account. A controls and workflow review could sit alongside delivery.";
    }
    if (blob.contains("cloud") || blob.contains("migrat")) {
      return "Cloud migration interest is visible. A phased migration assessment is a natural next offer.";
    }
    if (blob.contains("data") || blob.contains("analytics") || blob.contains("reporting")) {
      return "Reporting and data effort keeps coming up. Consider a data and analytics engagement.";
    }
    if (blob.contains("automat") || blob.contains("manual") || blob.contains("spreadsheet")
        || blob.contains("workflow") || blob.contains("by hand") || blob.contains("duplicate")) {
      return "The client has described manual work. Consider proposing process automation.";
    }
    return null;
  }

  public static String risk(Client client, boolean overdue, long days) {
    if (client.getStatus() == ClientStatus.AT_RISK || overdue || days >= 14) {
      return "At Risk";
    }
    if (client.getPriority() == PriorityLevel.HIGH || days >= 8) {
      return "High";
    }
    if (client.getPriority() == PriorityLevel.MEDIUM) {
      return "Medium";
    }
    return "Low";
  }

  private static boolean present(String value) {
    return value != null && !value.isBlank();
  }

  private static boolean contains(String value, String needle) {
    return value != null && value.toLowerCase(Locale.ENGLISH).contains(needle);
  }

  private static String text(String value) {
    return value == null ? "" : value;
  }

  private static String capitalize(String value) {
    if (value.isBlank()) {
      return value;
    }
    return Character.toUpperCase(value.charAt(0)) + value.substring(1);
  }
}
