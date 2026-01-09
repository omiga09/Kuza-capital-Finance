package Kuza.Capital.Finance.common.auth.services.command;

import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import org.springframework.security.core.Authentication;

public interface AuthCommandService {
    void changePasswordByEmailAndOldPassword(String email, String oldPassword, String newPassword);
    LoginResponseDto login(LoginRequestDto req);
    void requestPasswordReset(String email);
    void confirmPasswordReset(String email, String otp, String newPassword);
    UserCreateRequestDto editProfile(Authentication auth, ProfileEditRequestDto req);
    void resendOtp(String email);
}
