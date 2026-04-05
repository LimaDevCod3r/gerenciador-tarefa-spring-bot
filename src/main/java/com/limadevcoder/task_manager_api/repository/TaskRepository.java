package com.limadevcoder.task_manager_api.repository;

import com.limadevcoder.task_manager_api.domain.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;


public interface TaskRepository extends JpaRepository<Task, Long> {
}
