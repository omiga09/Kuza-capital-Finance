package Kuza.Capital.Finance.common.auth.services.command;



import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;

import java.util.Set;


public interface SuperAdminCommandService {
    UserResponseDto createUser(CreateUserRequestDto request);
    RoleResponseDto assignPermissionsToRole(Long roleId, Set<String> permissionNames);
    UserResponseDto assignRolesToUserEntity(Long entityId, Set<String> roleNames);
    UserResponseDto verifyOtp(User user, String code);
    PermissionResponseDto createPermission(CreatePermissionRequestDto request);
    PermissionResponseDto updatePermission(Long id, PermissionUpdateRequestDto request);
    void deletePermission(Long id);
    RoleResponseDto createRole(CreateRoleRequestDto request);
    RoleResponseDto updateRole(Long id, UpdateRoleRequestDto request);
    void deleteRole(Long id);

}
