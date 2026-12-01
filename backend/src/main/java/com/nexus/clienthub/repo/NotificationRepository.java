package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
  List<Notification> findAllByOrderByCreatedAtDesc();
}
