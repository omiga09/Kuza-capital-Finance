package Kuza.Capital.Finance.common.auth.dto.command;

import Kuza.Capital.Finance.common.enums.EntityType;

import java.util.Set;

public record CreateRoleRequestDto(
        String name,
        EntityType entityType,
        Set<Long>permissionIds
){}
