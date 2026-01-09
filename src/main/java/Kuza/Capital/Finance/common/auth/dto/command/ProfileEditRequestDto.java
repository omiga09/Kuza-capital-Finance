package Kuza.Capital.Finance.common.auth.dto.command;

public record ProfileEditRequestDto(
      String firstName,
      String lastName,
      String email,
      String phone
){}
