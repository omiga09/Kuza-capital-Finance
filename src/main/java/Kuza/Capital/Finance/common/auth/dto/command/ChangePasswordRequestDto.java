package Kuza.Capital.Finance.common.auth.dto.command;


public record ChangePasswordRequestDto(
   String email,
   String oldPassword,
   String newPassword
){}
