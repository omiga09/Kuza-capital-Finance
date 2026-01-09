package Kuza.Capital.Finance.common.auth.dto.command;

public record PasswordResetRequestDto(
        String email,
        String otp,
        String newPassword
){}
