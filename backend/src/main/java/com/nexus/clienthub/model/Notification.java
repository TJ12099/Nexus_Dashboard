package com.nexus.clienthub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String tone;

  @Column(nullable = false, length = 500)
  private String message;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "client_id")
  private Client client;

  @Column(name = "is_read")
  private boolean readFlag;

  private LocalDateTime createdAt;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getTone() { return tone; }
  public void setTone(String tone) { this.tone = tone; }
  public String getMessage() { return message; }
  public void setMessage(String message) { this.message = message; }
  public Client getClient() { return client; }
  public void setClient(Client client) { this.client = client; }
  public boolean isRead() { return readFlag; }
  public void setRead(boolean read) { this.readFlag = read; }
  public LocalDateTime getCreatedAt() { return createdAt; }
  public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
