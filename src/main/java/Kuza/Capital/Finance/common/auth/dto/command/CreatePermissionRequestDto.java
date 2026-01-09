package Kuza.Capital.Finance.common.auth.dto.command;


public record CreatePermissionRequestDto(
     String name,
     String method,
     String endpoint,
     String description
){}