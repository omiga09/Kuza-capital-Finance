package Kuza.Capital.Finance.common.auth.dto.query;


public record LoginResponseDto(
        String token,
        String email,
        String userType,
        Long userEntityId,
        String entityType,
        String subRole

) {}
