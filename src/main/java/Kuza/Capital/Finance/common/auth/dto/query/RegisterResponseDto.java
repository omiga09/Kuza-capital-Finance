package Kuza.Capital.Finance.common.auth.dto.query;


public record RegisterResponseDto(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String userType,
        boolean isEmailVerified,
        boolean isAccountActive
){}
