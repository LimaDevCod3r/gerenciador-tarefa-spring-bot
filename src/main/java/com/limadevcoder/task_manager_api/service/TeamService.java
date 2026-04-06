package com.limadevcoder.task_manager_api.service;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import com.limadevcoder.task_manager_api.domain.model.Team;
import com.limadevcoder.task_manager_api.domain.model.TeamMember;
import com.limadevcoder.task_manager_api.domain.model.User;
import com.limadevcoder.task_manager_api.dto.request.TeamRequestDTO;
import com.limadevcoder.task_manager_api.dto.response.TeamMemberResponseDTO;
import com.limadevcoder.task_manager_api.dto.response.TeamResponseDTO;
import com.limadevcoder.task_manager_api.exception.BusinessException;
import com.limadevcoder.task_manager_api.exception.NotFoundException;
import com.limadevcoder.task_manager_api.mapper.TeamMapper;
import com.limadevcoder.task_manager_api.repository.TaskRepository;
import com.limadevcoder.task_manager_api.repository.TeamMemberRepository;
import com.limadevcoder.task_manager_api.repository.TeamRepository;
import com.limadevcoder.task_manager_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {
    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final TeamMapper teamMapper;
    private final TaskRepository taskRepository;


    public TeamResponseDTO createTeam(TeamRequestDTO request) {

        long seniorCount = request.getMembers().stream().filter(m -> m.getRoleInTeam() == Role.SENIOR).count();
        long juniorCount = request.getMembers().stream().filter(m -> m.getRoleInTeam() == Role.JUNIOR).count();
        long internCount = request.getMembers().stream().filter(m -> m.getRoleInTeam() == Role.INTERN).count();

        if (seniorCount < 2) {
            throw new BusinessException("A team must have at least 2 Senior developers");
        }

        if (juniorCount > 4) {
            throw new BusinessException("A team can have at most 4 Junior developers");
        }

        if (internCount > 2) {
            throw new BusinessException("A team can have at most 2 Intern developers");
        }

        Team team = Team.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        teamRepository.save(team);

        Map<Long, User> userCache = request.getMembers().stream().map(m -> userRepository.findById(m.getUserId()

                        ).orElseThrow(() -> new NotFoundException("User with id " + m.getUserId() + " not found"))

                )
                .collect(Collectors.toMap(User::getId, u -> u));


        List<TeamMember> members = request.getMembers().stream()
                .map(memberDTO -> {
                    TeamMember member = TeamMember.builder()
                            .team(team)
                            .user(userCache.get(memberDTO.getUserId()))
                            .roleInTeam(memberDTO.getRoleInTeam())
                            .build();
                    return teamMemberRepository.save(member);
                })
                .toList();

        return teamMapper.toResponse(team, members);
    }

    public void deleteTeam(Long teamId) {
        var team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team with id " + teamId + " not found"));

        var tasks = taskRepository.findByTeam(team);
        taskRepository.deleteAll(tasks);

        teamMemberRepository.deleteAll(teamMemberRepository.findByTeam(team));

        teamRepository.delete(team);
    }


    public List<TeamMemberResponseDTO> getTeamMembers(Long teamId) {
        var team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team with id " + teamId + " not found"));

        var members = teamMemberRepository.findByTeam(team);

        return members.stream()
                .map(m -> TeamMemberResponseDTO.builder()
                        .userId(m.getUser().getId())
                        .username(m.getUser().getUsername())
                        .roleInTeam(m.getRoleInTeam())
                        .build())
                .toList();
    }
}
