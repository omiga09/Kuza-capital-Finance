package Kuza.Capital.Finance.common.auth.mapper.command;


import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.auth.entities.User;

public interface SuperAdminCommandMapper {
    RoleResponseDto toRoleResponse(Role role);
    UserResponseDto toUserResponse(User user);
}