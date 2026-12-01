package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.UserAccount;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
  Optional<UserAccount> findByEmailIgnoreCase(String email);
  List<UserAccount> findAllByOrderByNameAsc();
}
