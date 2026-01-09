package Kuza.Capital.Finance.common.auth.mapper.query;


import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;

public interface PermissionQueryMapper {
    PermissionResponseDto toResponse(Permission permission);
}