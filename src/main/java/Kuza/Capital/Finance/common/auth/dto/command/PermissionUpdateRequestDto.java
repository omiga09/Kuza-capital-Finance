package Kuza.Capital.Finance.common.auth.dto.command;


public record PermissionUpdateRequestDto(
    String name,
    String method,
    String endpoint,
    String description
){}
