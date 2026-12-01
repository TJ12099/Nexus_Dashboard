package com.nexus.clienthub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "staff")
public class UserAccount {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false, unique = true)
  private String email;

  @Column(nullable = false)
  private String passwordHash;

  private String title;
  private String department;
  private String phone;
  private String initials;

  private boolean notifyFollowUps = true;
  private boolean notifyMeetings = true;
  private boolean notifyAi = true;
  private String language = "English (UK)";
  private String dateFormat = "DD MMM YYYY";

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPasswordHash() { return passwordHash; }
  public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
  public String getTitle() { return title; }
  public void setTitle(String title) { this.title = title; }
  public String getDepartment() { return department; }
  public void setDepartment(String department) { this.department = department; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getInitials() { return initials; }
  public void setInitials(String initials) { this.initials = initials; }
  public boolean isNotifyFollowUps() { return notifyFollowUps; }
  public void setNotifyFollowUps(boolean notifyFollowUps) { this.notifyFollowUps = notifyFollowUps; }
  public boolean isNotifyMeetings() { return notifyMeetings; }
  public void setNotifyMeetings(boolean notifyMeetings) { this.notifyMeetings = notifyMeetings; }
  public boolean isNotifyAi() { return notifyAi; }
  public void setNotifyAi(boolean notifyAi) { this.notifyAi = notifyAi; }
  public String getLanguage() { return language; }
  public void setLanguage(String language) { this.language = language; }
  public String getDateFormat() { return dateFormat; }
  public void setDateFormat(String dateFormat) { this.dateFormat = dateFormat; }
}
