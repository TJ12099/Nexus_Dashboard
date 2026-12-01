package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.AiRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiRecordRepository extends JpaRepository<AiRecord, Long> {
  List<AiRecord> findTop30ByOrderByCreatedAtDesc();
  List<AiRecord> findByClientIdOrderByCreatedAtDesc(Long clientId);
}
