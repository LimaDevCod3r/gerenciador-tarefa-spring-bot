package com.limadevcoder.task_manager_api.mapper;

import com.limadevcoder.task_manager_api.domain.model.Task;
import com.limadevcoder.task_manager_api.dto.request.TaskRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.TaskResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper implements BaseMapper<Task, TaskRequestDTO, TaskResponseDTO> {

    @Override
    public Task toEntity(TaskRequestDTO taskRequestDTO) {
        if (taskRequestDTO == null) {
            return null;
        }

        return Task.builder()
                .title(taskRequestDTO.getTitle())
                .description(taskRequestDTO.getDescription())
                .priority(taskRequestDTO.getPriority())
                .difficulty(taskRequestDTO.getDifficulty())
                .dueDate(taskRequestDTO.getDueDate())
                .build();
    }

    @Override
    public TaskResponseDTO toResponse(Task task) {

        if (task == null) {
            return null;
        }

        return TaskResponseDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .difficulty(task.getDifficulty())
                .dueDate(task.getDueDate())
                .completed(task.getCompleted())
                .createdAt(task.getCreatedAt())
                .build();
    }

}

