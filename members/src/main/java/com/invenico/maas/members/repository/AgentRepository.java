package com.invenico.maas.members.repository;

import com.invenico.maas.members.model.Agent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, String> {
    Page<Agent> findAllByServiceProviderId(Long serviceProviderId, Pageable pageRequest);

    Optional<Agent> findByUserUsername(String username);

    @Query("SELECT COUNT(a.id) FROM Agent a")
    long countAll();
}
