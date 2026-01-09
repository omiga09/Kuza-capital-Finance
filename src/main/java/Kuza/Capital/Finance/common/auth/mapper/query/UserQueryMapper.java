package Kuza.Capital.Finance.common.auth.mapper.query;


import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RegisterResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;

public interface UserQueryMapper {
    RegisterResponseDto toRegisterResponse(User user);
    LoginResponseDto toLoginResponse(User user, String token);
}

