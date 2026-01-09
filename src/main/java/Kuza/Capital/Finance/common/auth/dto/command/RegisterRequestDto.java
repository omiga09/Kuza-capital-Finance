package Kuza.Capital.Finance.common.auth.dto.command;


import Kuza.Capital.Finance.common.enums.UserType;

public record RegisterRequestDto(
  String firstName,
  String lastName,
  String email,
  String phone,
  UserType userType,
  String password
){}
