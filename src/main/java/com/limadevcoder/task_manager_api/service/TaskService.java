package com.limadevcoder.task_manager_api.service;

import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import com.limadevcoder.task_manager_api.domain.enums.TaskStatus;
import com.limadevcoder.task_manager_api.dto.request.TaskRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.TaskResponseDTO;
import com.limadevcoder.task_manager_api.mapper.TaskMapper;
import com.limadevcoder.task_manager_api.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;


    public TaskResponseDTO save(TaskRequestDTO taskRequest) {

        String title = taskRequest.getTitle() == null ? null : taskRequest.getTitle().trim();
        String description = taskRequest.getDescription() == null ? null : taskRequest.getDescription().trim();

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }

        if (description != null && description.isBlank()) {
            description = null;
        }

        var taskEntity = taskMapper.toEntity(taskRequest);
        taskEntity.setStatus(TaskStatus.PENDING);
        taskEntity.setPriority(TaskPriority.LOW);
        taskEntity.setCompleted(false);

        var savedTask = taskRepository.save(taskEntity);

        return taskMapper.toResponse(savedTask);
    }


    public Page<TaskResponseDTO> findAll(Pageable pageable) {
        return taskRepository
                .findAll(pageable)
                .map(taskMapper::toResponse);
    }
}
