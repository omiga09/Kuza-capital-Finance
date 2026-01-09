package Kuza.Capital.Finance.common.auth.dto.command;

import Kuza.Capital.Finance.common.enums.EntitySubRole;
import Kuza.Capital.Finance.common.enums.EntityType;
import Kuza.Capital.Finance.common.enums.UserType;

import java.util.Set;

public record CreateUserRequestDto(
        EntitySubRole subRole,
        Long entityOwnerId,
        String firstName,
        String lastName,
        String phone,
        UserType userType,
        EntityType entityType,
        String email,
        Set<Long> roles
) {}
