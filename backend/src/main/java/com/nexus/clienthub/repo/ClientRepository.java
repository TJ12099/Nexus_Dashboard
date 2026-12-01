package com.nexus.clienthub.repo;

import com.nexus.clienthub.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {}
