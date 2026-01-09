package Kuza.Capital.Finance.common.auth.services.query;


import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import org.springframework.security.core.Authentication;

public interface AuthQueryService {
    UserResponseDto getMyProfile(Authentication auth);
    User getUserByEmail(String email);
}
