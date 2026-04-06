package com.limadevcoder.task_manager_api.repository;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import com.limadevcoder.task_manager_api.domain.model.Team;
import com.limadevcoder.task_manager_api.domain.model.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByTeam(Team team);
    long countByTeamAndRoleInTeam(Team team, Role roleInTeam);
}
