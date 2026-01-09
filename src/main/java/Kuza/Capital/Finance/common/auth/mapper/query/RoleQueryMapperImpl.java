package Kuza.Capital.Finance.common.auth.mapper.query;

import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RoleQueryMapperImpl implements RoleQueryMapper {

    @Override
    public RoleResponseDto toResponse(Role role) {
        if (role == null) return null;
        return new RoleResponseDto(
                role.getId(),
                role.getName(),
                role.getEntityType().name(),
                role.getPermissions().stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet())
        );
    }
}