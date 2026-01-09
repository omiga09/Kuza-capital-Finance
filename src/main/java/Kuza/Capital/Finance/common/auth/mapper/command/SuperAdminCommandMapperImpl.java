package Kuza.Capital.Finance.common.auth.mapper.command;

import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.auth.entities.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SuperAdminCommandMapperImpl implements SuperAdminCommandMapper {


    @Override
    public RoleResponseDto toRoleResponse(Role role) {
        return new RoleResponseDto(
                role.getId(),
                role.getName(),
                role.getEntityType().name(),
                role.getPermissions().stream()
                        .map(Permission::getName)
                        .collect(Collectors.toSet())
        );
    }

    @Override
    public UserResponseDto toUserResponse(User user) {
        String displayName = user.getFirstName() + " " + user.getLastName();
        UserResponseDto.Profile profile = new UserResponseDto.Profile(
                displayName,
                user.getEmail(),
                user.getPhone()
        );

        return new UserResponseDto(
                profile,
                List.of(user.getUserType().name()),
                Map.of("message", "Login successful. OTP has been sent to your email/phone.") // ✅ sasa ni Map
        );

    }
}
