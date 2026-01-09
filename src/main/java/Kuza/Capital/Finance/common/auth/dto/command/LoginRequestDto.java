package Kuza.Capital.Finance.common.auth.dto.command;


public record LoginRequestDto(
    String email,
    String password
){}
