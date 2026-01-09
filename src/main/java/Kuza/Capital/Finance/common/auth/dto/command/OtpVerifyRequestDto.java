package Kuza.Capital.Finance.common.auth.dto.command;

public record OtpVerifyRequestDto(
         String email,
         String phone,
         String otp
    ){}
