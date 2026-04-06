package com.limadevcoder.task_manager_api.dto.request;

import com.limadevcoder.task_manager_api.domain.enums.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeamMemberRequestDTO {
    @NotNull(message = "User ID is required.")
    private Long userId;

    @NotNull(message = "Role is required.")
    private Role roleInTeam;
}