package com.nexus.clienthub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tasks")
public class TaskItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "client_id")
  private Client client;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "assignee_id")
  private UserAccount assignee;

  @Enumerated(EnumType.STRING)
  private PriorityLevel priority = PriorityLevel.MEDIUM;

  private LocalDate dueDate;
  private String dueTime;

  @Enumerated(EnumType.STRING)
  private TaskStatus status = TaskStatus.TODO;

  @Column(length = 2000)
  private String notes;

  private boolean followUp;
  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public Client getClient() { return client; }
  public void setClient(Client client) { this.client = client; }
  public UserAccount getAssignee() { return assignee; }
  public void setAssignee(UserAccount assignee) { this.assignee = assignee; }
  public PriorityLevel getPriority() { return priority; }
  public void setPriority(PriorityLevel priority) { this.priority = priority; }
  public LocalDate getDueDate() { return dueDate; }
  public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
  public String getDueTime() { return dueTime; }
  public void setDueTime(String dueTime) { this.dueTime = dueTime; }
  public TaskStatus getStatus() { return status; }
  public void setStatus(TaskStatus status) { this.status = status; }
  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }
  public boolean isFollowUp() { return followUp; }
  public void setFollowUp(boolean followUp) { this.followUp = followUp; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
