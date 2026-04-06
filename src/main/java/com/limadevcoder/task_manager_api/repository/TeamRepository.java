package com.limadevcoder.task_manager_api.repository;

import com.limadevcoder.task_manager_api.domain.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TeamRepository extends JpaRepository<Team, Long> {
}
