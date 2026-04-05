package com.limadevcoder.task_manager_api.controller;

import com.limadevcoder.task_manager_api.dto.request.TaskRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.TaskResponseDTO;
import com.limadevcoder.task_manager_api.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/task")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    public ResponseEntity<TaskResponseDTO> saveTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        var response = taskService.save(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
