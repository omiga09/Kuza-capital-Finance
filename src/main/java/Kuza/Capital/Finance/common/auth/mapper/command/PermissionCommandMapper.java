package Kuza.Capital.Finance.common.auth.mapper.command;


import Kuza.Capital.Finance.common.auth.dto.command.CreatePermissionRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.PermissionUpdateRequestDto;
import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;

public interface PermissionCommandMapper {
    Permission toEntity(CreatePermissionRequestDto request);
    void updateEntity(PermissionUpdateRequestDto request, Permission permission);
    PermissionResponseDto toResponse(Permission permission);
}