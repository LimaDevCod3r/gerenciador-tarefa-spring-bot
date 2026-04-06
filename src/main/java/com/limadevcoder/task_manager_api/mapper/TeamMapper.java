package com.limadevcoder.task_manager_api.mapper;

import com.limadevcoder.task_manager_api.domain.model.Team;
import com.limadevcoder.task_manager_api.domain.model.TeamMember;
import com.limadevcoder.task_manager_api.dto.response.TeamMemberResponseDTO;
import com.limadevcoder.task_manager_api.dto.response.TeamResponseDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TeamMapper {

    public TeamResponseDTO toResponse(Team team, List<TeamMember> members) {
        List<TeamMemberResponseDTO> memberDTOs = members.stream()
                .map(m -> TeamMemberResponseDTO.builder()
                        .userId(m.getUser().getId())
                        .username(m.getUser().getUsername())
                        .roleInTeam(m.getRoleInTeam())
                        .build())
                .toList();

        return TeamResponseDTO.builder()
                .id(team.getId())
                .name(team.getName())
                .description(team.getDescription())
                .createdAt(team.getCreatedAt())
                .members(memberDTOs)
                .build();
    }
}