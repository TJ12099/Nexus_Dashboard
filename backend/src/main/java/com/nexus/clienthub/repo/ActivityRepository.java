package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.Activity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
  List<Activity> findByClientIdAndReportOnlyFalseOrderByOccurredOnDesc(Long clientId);
  List<Activity> findByReportOnlyFalseOrderByOccurredOnDesc();
  List<Activity> findAllByOrderByOccurredOnAsc();
}
