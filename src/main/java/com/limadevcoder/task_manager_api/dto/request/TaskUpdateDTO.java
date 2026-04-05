package com.limadevcoder.task_manager_api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskUpdateDTO {
    private String title;
    private String description;
}
