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
@Table(name = "clients")
public class Client {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String organisation;

  private String industry;
  private String contactPerson;
  private String email;
  private String phone;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "assignee_id")
  private UserAccount assignee;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ClientStatus status = ClientStatus.NEW;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PriorityLevel priority = PriorityLevel.MEDIUM;

  private LocalDate lastInteraction;
  private LocalDate nextFollowUp;
  private LocalDate clientSince;

  private String currentProject;

  @Enumerated(EnumType.STRING)
  private ProjectPhase phase = ProjectPhase.DISCOVERY;

  private Integer progress = 0;

  @Column(length = 4000)
  private String notes;

  @Column(length = 2000)
  private String painPoints;

  @Column(length = 2000)
  private String stakeholders;

  @Column(length = 2000)
  private String requirements;

  @Column(length = 2000)
  private String technicalConstraints;

  @Column(length = 2000)
  private String compliance;

  @Column(length = 2000)
  private String contracts;

  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getOrganisation() { return organisation; }
  public void setOrganisation(String organisation) { this.organisation = organisation; }
  public String getIndustry() { return industry; }
  public void setIndustry(String industry) { this.industry = industry; }
  public String getContactPerson() { return contactPerson; }
  public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public UserAccount getAssignee() { return assignee; }
  public void setAssignee(UserAccount assignee) { this.assignee = assignee; }
  public ClientStatus getStatus() { return status; }
  public void setStatus(ClientStatus status) { this.status = status; }
  public PriorityLevel getPriority() { return priority; }
  public void setPriority(PriorityLevel priority) { this.priority = priority; }
  public LocalDate getLastInteraction() { return lastInteraction; }
  public void setLastInteraction(LocalDate lastInteraction) { this.lastInteraction = lastInteraction; }
  public LocalDate getNextFollowUp() { return nextFollowUp; }
  public void setNextFollowUp(LocalDate nextFollowUp) { this.nextFollowUp = nextFollowUp; }
  public LocalDate getClientSince() { return clientSince; }
  public void setClientSince(LocalDate clientSince) { this.clientSince = clientSince; }
  public String getCurrentProject() { return currentProject; }
  public void setCurrentProject(String currentProject) { this.currentProject = currentProject; }
  public ProjectPhase getPhase() { return phase; }
  public void setPhase(ProjectPhase phase) { this.phase = phase; }
  public Integer getProgress() { return progress; }
  public void setProgress(Integer progress) { this.progress = progress; }
  public String getNotes() { return notes; }
  public void setNotes(String notes) { this.notes = notes; }
  public String getPainPoints() { return painPoints; }
  public void setPainPoints(String painPoints) { this.painPoints = painPoints; }
  public String getStakeholders() { return stakeholders; }
  public void setStakeholders(String stakeholders) { this.stakeholders = stakeholders; }
  public String getRequirements() { return requirements; }
  public void setRequirements(String requirements) { this.requirements = requirements; }
  public String getTechnicalConstraints() { return technicalConstraints; }
  public void setTechnicalConstraints(String technicalConstraints) { this.technicalConstraints = technicalConstraints; }
  public String getCompliance() { return compliance; }
  public void setCompliance(String compliance) { this.compliance = compliance; }
  public String getContracts() { return contracts; }
  public void setContracts(String contracts) { this.contracts = contracts; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
  public LocalDateTime getUpdatedAt() { return updatedAt; }
  public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
