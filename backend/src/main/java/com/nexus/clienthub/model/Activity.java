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
import java.time.LocalDateTime;

@Entity
@Table(name = "activities")
public class Activity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "client_id")
  private Client client;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "actor_id")
  private UserAccount actor;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ActivityType type;

  @Column(nullable = false)
  private String title;

  @Column(length = 2000)
  private String detail;

  private LocalDateTime occurredOn;
  private boolean reportOnly;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public Client getClient() { return client; }
  public void setClient(Client client) { this.client = client; }
  public UserAccount getActor() { return actor; }
  public void setActor(UserAccount actor) { this.actor = actor; }
  public ActivityType getType() { return type; }
  public void setType(ActivityType type) { this.type = type; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDetail() { return detail; }
  public void setDetail(String detail) { this.detail = detail; }
  public LocalDateTime getOccurredOn() { return occurredOn; }
  public void setOccurredOn(LocalDateTime occurredOn) { this.occurredOn = occurredOn; }
  public boolean isReportOnly() { return reportOnly; }
  public void setReportOnly(boolean reportOnly) { this.reportOnly = reportOnly; }
}
