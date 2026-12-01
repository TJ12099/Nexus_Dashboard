package com.nexus.clienthub.dto;

public final class Requests {
  private Requests() {}

  public record Login(String email, String password) {}

  public record ClientWrite(
      String organisation,
      String industry,
      String contactPerson,
      String email,
      String phone,
      Long assigneeId,
      String status,
      String priority,
      String nextFollowUp,
      String currentProject,
      String phase,
      Integer progress,
      String notes,
      String painPoints,
      String stakeholders,
      String requirements,
      String technicalConstraints,
      String compliance,
      String contracts) {}

  public record TaskWrite(
      String title,
      Long clientId,
      Long assigneeId,
      String priority,
      String dueDate,
      String dueTime,
      String status,
      String notes,
      Boolean followUp) {}

  public record TaskPatch(String status, String priority, String notes) {}

  public record NoteWrite(String text) {}

  public record ActivityWrite(String type, String title, String detail) {}

  public record AiClient(Long clientId) {}

  public record Meeting(Long clientId, String notes) {}

  public record ProfileWrite(
      String name,
      String phone,
      String title,
      String department,
      Boolean notifyFollowUps,
      Boolean notifyMeetings,
      Boolean notifyAi,
      String language,
      String dateFormat) {}

  public record PasswordWrite(String current, String next) {}
}
