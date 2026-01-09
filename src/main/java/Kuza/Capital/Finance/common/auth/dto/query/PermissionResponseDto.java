package Kuza.Capital.Finance.common.auth.dto.query;

public record PermissionResponseDto(
       Long id,
       String name,
       String method,
       String endpoint,
       String description
) {}
