package com.limadevcoder.task_manager_api.dto.request;

import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskRequestDTO {

    @NotBlank(message = "Title is required.")
    @Size(min = 3, max = 150, message = "Title must contain between 3 and 150 characters.")
    private String title;

    @Size(max = 1000, message = "Description must contain a maximum of 1000 characters.")
    private String description;

    private TaskPriority priority;
}