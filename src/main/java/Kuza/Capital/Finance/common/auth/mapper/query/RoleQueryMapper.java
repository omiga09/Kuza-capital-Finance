package Kuza.Capital.Finance.common.auth.mapper.query;


import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Role;

public interface RoleQueryMapper {
    RoleResponseDto toResponse(Role role);
}