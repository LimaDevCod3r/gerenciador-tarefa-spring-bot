package com.limadevcoder.task_manager_api.controller;

import com.limadevcoder.task_manager_api.dto.request.TeamRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.TeamMemberResponseDTO;
import com.limadevcoder.task_manager_api.dto.response.TeamResponseDTO;
import com.limadevcoder.task_manager_api.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/team")
@RequiredArgsConstructor
public class TeamController {
    private final TeamService teamService;

    @PostMapping
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<TeamResponseDTO> createTeam(@Valid @RequestBody TeamRequestDTO request) {
        var team = teamService.createTeam(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(team);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SENIOR')")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    public ResponseEntity<List<TeamMemberResponseDTO>> getTeamMembers(@PathVariable Long id) {
        var response = teamService.getTeamMembers(id);
        return ResponseEntity.ok(response);
    }
}
