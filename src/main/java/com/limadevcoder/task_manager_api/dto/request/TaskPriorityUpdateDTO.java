package com.limadevcoder.task_manager_api.dto.request;

import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskPriorityUpdateDTO {
    @NotNull(message = "Priority is required.")
    private TaskPriority priority;
}
