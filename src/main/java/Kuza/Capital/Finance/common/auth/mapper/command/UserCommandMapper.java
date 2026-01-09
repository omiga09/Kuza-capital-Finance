package Kuza.Capital.Finance.common.auth.mapper.command;


import Kuza.Capital.Finance.common.auth.dto.command.ProfileEditRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.RegisterRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.UserCreateRequestDto;
import Kuza.Capital.Finance.common.auth.entities.User;

public interface UserCommandMapper {
    User toEntity(RegisterRequestDto request);
    void updateEntity(ProfileEditRequestDto request, User user);
    UserCreateRequestDto toUserCreateCommand(User user);
}