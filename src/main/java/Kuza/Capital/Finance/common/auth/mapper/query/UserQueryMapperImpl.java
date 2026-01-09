package Kuza.Capital.Finance.common.auth.mapper.query;

import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RegisterResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@AllArgsConstructor
public class UserQueryMapperImpl implements UserQueryMapper {

    private final UserRepository userRepository;

    @Override
    public RegisterResponseDto toRegisterResponse(User user) {
        if (user == null) return null;
        return new RegisterResponseDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getUserType() != null ? user.getUserType().name() : null,
                user.isEmailVerified(),
                user.isAccountActive()
        );
    }

    @Override
    public LoginResponseDto toLoginResponse(User user, String token) {
        if (user == null) return null;

        return new LoginResponseDto(
                token,
                user.getEmail(),
                user.getUserType() != null ? user.getUserType().name() : null,
                user.getId(),
                user.getEntityType() != null ? user.getEntityType().name() : null,
                user.getSubRole() != null ? user.getSubRole().name() : null
        );
    }
}
