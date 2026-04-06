package com.limadevcoder.task_manager_api.repository;

import com.limadevcoder.task_manager_api.domain.model.Task;
import com.limadevcoder.task_manager_api.domain.model.Team;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByTeam(Team team);
}
