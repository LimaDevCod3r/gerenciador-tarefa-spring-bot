package com.limadevcoder.task_manager_api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskAssignDTO {
    @NotNull(message = "Assignee ID is required.")
    private Long assigneeId;
}
