package com.limadevcoder.task_manager_api.controller;

import com.limadevcoder.task_manager_api.dto.request.TaskAssignDTO;
import com.limadevcoder.task_manager_api.dto.request.TaskPriorityUpdateDTO;
import com.limadevcoder.task_manager_api.dto.request.TaskRequestDTO;
import com.limadevcoder.task_manager_api.dto.request.TaskStatusUpdateDTO;
import com.limadevcoder.task_manager_api.dto.request.TaskUpdateDTO;
import com.limadevcoder.task_manager_api.dto.response.TaskResponseDTO;
import com.limadevcoder.task_manager_api.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/task")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<TaskResponseDTO> saveTask(@Valid @RequestBody TaskRequestDTO requestDTO) {
        var response = taskService.save(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<TaskResponseDTO>> findAll(Pageable pageable) {
        var response = taskService.findAll(pageable);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> findById(@PathVariable Long id) {
        var response = taskService.findById(id);
        return ResponseEntity.ok().body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updatePartial(@PathVariable Long id, @RequestBody TaskUpdateDTO taskUpdateDTO) {
        taskService.updatePartial(id, taskUpdateDTO);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/priority")
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<TaskResponseDTO> updatePriority(@PathVariable Long id, @Valid @RequestBody TaskPriorityUpdateDTO request) {
        var response = taskService.updatePriority(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TaskResponseDTO> updateStatus(@PathVariable Long id, @Valid @RequestBody TaskStatusUpdateDTO request) {
        var response = taskService.updateStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<TaskResponseDTO> assignTask(@PathVariable Long id, @Valid @RequestBody TaskAssignDTO request) {
        var response = taskService.assignTask(id, request);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/accept")
    public ResponseEntity<Void> acceptTask(@PathVariable Long id) {
        taskService.acceptTask(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/decline")
    public ResponseEntity<Void> declineTask(@PathVariable Long id) {
        taskService.declineTask(id);
        return ResponseEntity.noContent().build();
    }
}
