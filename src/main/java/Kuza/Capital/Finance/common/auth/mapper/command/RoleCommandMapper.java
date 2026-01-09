package Kuza.Capital.Finance.common.auth.mapper.command;


import Kuza.Capital.Finance.common.auth.dto.command.CreateRoleRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.UpdateRoleRequestDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Role;

public interface RoleCommandMapper {
    Role toEntity(CreateRoleRequestDto request);
    void updateEntity(UpdateRoleRequestDto request, Role role);
    RoleResponseDto toResponse(Role role);
}