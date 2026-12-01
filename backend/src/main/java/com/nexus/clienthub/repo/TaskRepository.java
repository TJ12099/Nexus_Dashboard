package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.TaskItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<TaskItem, Long> {
  List<TaskItem> findByClientIdOrderByDueDateAsc(Long clientId);
  List<TaskItem> findAllByOrderByDueDateAsc();
}
