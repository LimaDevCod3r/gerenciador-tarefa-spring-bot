package com.limadevcoder.task_manager_api.service;

import com.limadevcoder.task_manager_api.domain.enums.TaskPriority;
import com.limadevcoder.task_manager_api.domain.enums.TaskStatus;
import com.limadevcoder.task_manager_api.domain.model.Task;
import com.limadevcoder.task_manager_api.domain.model.User;
import com.limadevcoder.task_manager_api.dto.request.*;
import com.limadevcoder.task_manager_api.dto.response.TaskResponseDTO;
import com.limadevcoder.task_manager_api.exception.BusinessException;
import com.limadevcoder.task_manager_api.exception.NotFoundException;
import com.limadevcoder.task_manager_api.mapper.TaskMapper;
import com.limadevcoder.task_manager_api.repository.TaskRepository;
import com.limadevcoder.task_manager_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final UserRepository userRepository;


    public TaskResponseDTO save(TaskRequestDTO taskRequest) {

        String title = taskRequest.getTitle() == null ? null : taskRequest.getTitle().trim();
        String description = taskRequest.getDescription() == null ? null : taskRequest.getDescription().trim();

        if (title == null || title.isBlank()) {
            throw new BusinessException("Title is required");
        }

        if (description != null && description.isBlank()) {
            description = null;
        }

        var taskEntity = taskMapper.toEntity(taskRequest);
        taskEntity.setStatus(TaskStatus.PENDING);
        taskEntity.setPriority(taskRequest.getPriority() != null ? taskRequest.getPriority() : TaskPriority.LOW);

        if (taskEntity.getPriority() == TaskPriority.MEDIUM && taskEntity.getDueDate() == null) {
            throw new BusinessException("Due date is required for MEDIUM priority tasks");
        }

        if (taskEntity.getPriority() == TaskPriority.HIGH) {
            if (taskEntity.getDueDate() == null) {
                throw new BusinessException("Due is required for HIGH priority tasks");
            }
            if (taskEntity.getDueDate().isAfter(LocalDate.now().plusDays(7))) {
                throw new BusinessException("High priority tasks must have a due date within 7 days");
            }
        }


        taskEntity.setCompleted(false);

        var savedTask = taskRepository.save(taskEntity);

        return taskMapper.toResponse(savedTask);
    }


    public Page<TaskResponseDTO> findAll(Pageable pageable) {
        Page<Task> page = taskRepository.findAll(pageable);

        if (pageable.getSort().isEmpty()) {
            List<Task> sorted = page.getContent().stream()
                    .sorted(Comparator.comparingInt(t -> t.getPriority().ordinal()))
                    .toList();
            return new PageImpl<>(sorted, pageable, page.getTotalElements())
                    .map(taskMapper::toResponse);
        }

        return page.map(taskMapper::toResponse);
    }

    public TaskResponseDTO findById(Long taskId) {
        var task = getEntity(taskId);
        return taskMapper.toResponse(task);
    }


    public void updatePartial(Long taskId, TaskUpdateDTO taskUpdate) {

        var task = getEntity(taskId);

        if (taskUpdate.getTitle() != null) {
            String title = taskUpdate.getTitle().trim();
            if (title.isBlank()) {
                throw new BusinessException("Title cannot be empty");
            }
            task.setTitle(title);
        }

        if (taskUpdate.getDescription() != null) {
            String description = taskUpdate.getDescription().trim();
            task.setDescription(description.isBlank() ? null : description);
        }

        var updated = taskRepository.save(task);

        taskMapper.toResponse(updated);
    }

    public void delete(Long taskId) {
        var task = getEntity(taskId);
        taskRepository.delete(task);
    }

    public TaskResponseDTO updatePriority(Long taskId, TaskPriorityUpdateDTO request) {
        var task = getEntity(taskId);
        task.setPriority(request.getPriority());

        if (request.getPriority() == TaskPriority.HIGH && task.getDueDate() == null) {
            throw new BusinessException("Due date is required for HIGH priority tasks");
        }
        if (request.getPriority() == TaskPriority.MEDIUM && task.getDueDate() == null) {
            throw new BusinessException("Due date is required for MEDIUM priority tasks");
        }
        if (request.getPriority() == TaskPriority.HIGH && task.getDueDate().isAfter(LocalDate.now().plusDays(7))) {
            throw new BusinessException("High priority tasks must have a due date within 7 days");
        }

        var updated = taskRepository.save(task);
        return taskMapper.toResponse(updated);
    }

    public TaskResponseDTO updateStatus(Long taskId, TaskStatusUpdateDTO request) {
        var task = getEntity(taskId);
        validateStatusTransition(task, request.getStatus());
        task.setStatus(request.getStatus());
        var updated = taskRepository.save(task);
        return taskMapper.toResponse(updated);
    }

    public TaskResponseDTO assignTask(Long taskId, TaskAssignDTO request){
        var task = getEntity(taskId);
        var user = userRepository.findById(request.getAssigneeId())
                .orElseThrow(() -> new NotFoundException("User with id " + request.getAssigneeId() + " not found"));

        task.setAssignee(user);
        task.setStatus(TaskStatus.PENDING);
        var updated = taskRepository.save(task);
        return taskMapper.toResponse(updated);
    }

    public void acceptTask(Long taskId) {
        var task = getEntity(taskId);
        var user = getAuthenticatedUser();

        if (task.getAssignee() == null || !task.getAssignee().getId().equals(user.getId())) {
            throw new BusinessException("This task was not assigned to you");
        }

        task.setStatus(TaskStatus.IN_PROGRESS);
        taskRepository.save(task);

    }

    public void declineTask(Long taskId) {
        var task = getEntity(taskId);
        var user = getAuthenticatedUser();

        if (task.getAssignee() == null || !task.getAssignee().getId().equals(user.getId())) {
            throw new BusinessException("This task was not assigned to you");
        }

        task.setAssignee(null);
        task.setStatus(TaskStatus.PENDING);
        taskRepository.save(task);
    }


    private User getAuthenticatedUser() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return (User) auth.getPrincipal();
    }


    private Task getEntity(Long taskId) {

        return taskRepository.findById(taskId)
                .orElseThrow(() -> new NotFoundException(
                        String.format("Task with id %d not found", taskId)
                ));
    }

    private void validateStatusTransition(Task task, TaskStatus newStatus) {
        TaskStatus currentStatus = task.getStatus();
        if (currentStatus == TaskStatus.PENDING && newStatus == TaskStatus.COMPLETED) {
            throw new BusinessException("Tasks must be IN_PROGRESS before being marked as COMPLETED");
        }
    }
}
