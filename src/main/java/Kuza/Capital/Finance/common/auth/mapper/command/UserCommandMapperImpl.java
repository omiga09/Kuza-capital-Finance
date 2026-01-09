package Kuza.Capital.Finance.common.auth.mapper.command;

import Kuza.Capital.Finance.common.auth.dto.command.ProfileEditRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.RegisterRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.UserCreateRequestDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import org.springframework.stereotype.Component;

@Component
public class UserCommandMapperImpl implements UserCommandMapper {

    @Override
    public User toEntity(RegisterRequestDto request) {
        User user = new User();
        user.setEmail(request.email());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setPassword(request.password());
        user.setUserType(request.userType());
        return user;
    }

    @Override
    public void updateEntity(ProfileEditRequestDto request, User user) {
        if (request.firstName() != null) user.setFirstName(request.firstName());
        if (request.lastName() != null) user.setLastName(request.lastName());
        if (request.email() != null) user.setEmail(request.email());
        if (request.phone() != null) user.setPhone(request.phone());
    }

    @Override
    public UserCreateRequestDto toUserCreateCommand(User user) {
        return new UserCreateRequestDto(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getUserType()
        );
    }
}
