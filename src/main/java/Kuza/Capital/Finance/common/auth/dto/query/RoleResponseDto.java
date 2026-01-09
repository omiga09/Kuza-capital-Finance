package Kuza.Capital.Finance.common.auth.dto.query;

import java.util.Set;

public record RoleResponseDto(
        Long id,
        String name,
        String entityType,
        Set<String> permissions
) {}
