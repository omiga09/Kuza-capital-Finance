package Kuza.Capital.Finance.common.auth.mapper.command;

import Kuza.Capital.Finance.common.auth.dto.command.CreateRoleRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.UpdateRoleRequestDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class RoleCommandMapperImpl implements RoleCommandMapper {

    @Override
    public Role toEntity(CreateRoleRequestDto request) {
        Role role = new Role();
        role.setName(request.name());
        role.setEntityType(request.entityType());
        return role;
    }

    @Override
    public void updateEntity(UpdateRoleRequestDto request, Role role) {
        role.setName(request.name());
        role.setEntityType(request.entityType());
    }

    @Override
    public RoleResponseDto toResponse(Role role) {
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