package com.limadevcoder.task_manager_api.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.limadevcoder.task_manager_api.domain.enums.TaskDifficulty;
import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TaskRequestDTO {

    @NotBlank(message = "Title is required.")
    @Size(min = 3, max = 150, message = "Title must contain between 3 and 150 characters.")
    private String title;

    @Size(max = 1000, message = "Description must contain a maximum of 1000 characters.")
    private String description;

    private TaskPriority priority;

    private TaskDifficulty difficulty;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    @Future(message = "Due date must be in the future")
    private LocalDate dueDate;
}