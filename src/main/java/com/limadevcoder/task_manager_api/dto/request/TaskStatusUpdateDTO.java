package com.limadevcoder.task_manager_api.dto.request;

import com.limadevcoder.task_manager_api.domain.enums.TaskStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskStatusUpdateDTO {

    @NotNull(message = "Status is required.")
    private TaskStatus status;
}
