package Kuza.Capital.Finance.common.auth.controller.command;


import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.services.command.AuthCommandService;
import Kuza.Capital.Finance.common.auth.services.query.AuthQueryService;
import Kuza.Capital.Finance.common.configuration.response.StandardResponse;
import Kuza.Capital.Finance.common.configuration.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/entity")
@RequiredArgsConstructor
public class AuthEntityCommandController {

    private final AuthCommandService userCommandService;
    private final AuthQueryService userQueryService;
    private final OtpService otpService;


    @PostMapping("/login")
    public StandardResponse<LoginResponseDto> loginEntity(@RequestBody LoginRequestDto req) {
        LoginResponseDto responseDto = userCommandService.login(req);
        String msg = (responseDto.token() != null) ? "Login successful" : "OTP sent to your email. Please verify to continue.";
        return StandardResponse.success(
                200,
                msg, "/auth/login/entity",
                responseDto );
    }

    @PutMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public StandardResponse<UserCreateRequestDto> editMyProfile(
            @Valid @RequestBody ProfileEditRequestDto req,
            Authentication auth
    ) {
        UserCreateRequestDto updated = userCommandService.editProfile(auth, req);
        return StandardResponse.success(
                200,
                "Profile updated successfully",
                "/auth/me",
                updated
        );
    }

    @PostMapping("/change-password")
    public StandardResponse<String> changePassword(@Valid @RequestBody ChangePasswordRequestDto req) {
        userCommandService.changePasswordByEmailAndOldPassword(req.email(), req.oldPassword(), req.newPassword());
        return StandardResponse.success(200,
                "Password changed successfully",
                "/auth/change-password",
                "Password changed");
    }

    @PostMapping("/password-reset/request")
    public StandardResponse<String> requestReset(@Valid @RequestBody ResetPasswordRequestDto req) {
        userCommandService.requestPasswordReset(req.email());
        return StandardResponse.success(200,
                "OTP sent successfully",
                "/auth/password-reset/request",
                "OTP sent");
    }

    @PostMapping("/password-reset/confirm")
    public StandardResponse<String> confirmReset(@Valid @RequestBody PasswordResetRequestDto req) {
        userCommandService.confirmPasswordReset(req.email(), req.otp(), req.newPassword());
        return StandardResponse.success(200,
                "Password updated successfully",
                "/auth/password-reset/confirm",
                "Password updated");
    }

    @PostMapping("/verify-otp")
    public StandardResponse<UserResponseDto> verifyOtp(@RequestBody @Valid OtpVerifyRequestDto request) {
        User user = (User) userQueryService.getUserByEmail(request.email());
        UserResponseDto response = otpService.verifyOtp(user, request.otp());

        return StandardResponse.success(
                200,
                "OTP verified successfully",
                "/auth/verify-otp",
                response
        );
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<StandardResponse<Object>> resendOtp(@RequestBody ResendOtpRequestDto request) {
        try {
            userCommandService.resendOtp(request.email());

            return ResponseEntity.ok(
                    StandardResponse.success(
                            HttpStatus.OK.value(),
                            "OTP resent successfully. Please check your email.",
                            "/auth/resend-otp",
                            null
                    )
            );
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(
                    StandardResponse.error(
                            HttpStatus.BAD_REQUEST.value(),
                            ex.getMessage(),
                            "/auth/resend-otp"
                    )
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                    StandardResponse.error(
                            HttpStatus.BAD_REQUEST.value(),
                            ex.getMessage(),
                            "/auth/resend-otp"
                    )
            );
        }
    }
}
