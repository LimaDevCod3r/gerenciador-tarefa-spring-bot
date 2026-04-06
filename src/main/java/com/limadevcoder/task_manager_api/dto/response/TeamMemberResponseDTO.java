package com.limadevcoder.task_manager_api.dto.response;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TeamMemberResponseDTO {
    private Long userId;
    private String username;
    private Role roleInTeam;
}
