package com.limadevcoder.task_manager_api.dto.response;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.limadevcoder.task_manager_api.domain.enums.TaskDifficulty;
import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import com.limadevcoder.task_manager_api.domain.enums.TaskStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonPropertyOrder(
        {
                "id",
                "title",
                "description",
                "status",
                "priority",
                "dueDate",
                "completed",
                "createdAt"
        }
)
@Getter
@Builder
public class TaskResponseDTO {

    private Long id;

    private String title;

    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    private TaskDifficulty difficulty;
    private LocalDate dueDate;

    private Boolean completed;

    private LocalDateTime createdAt;
}