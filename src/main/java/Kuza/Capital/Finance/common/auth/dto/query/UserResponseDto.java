package Kuza.Capital.Finance.common.auth.dto.query;

import java.util.List;
import java.util.Map;

public record UserResponseDto(
        Profile profile,
        List<String> roles,
        Map<String, String> response
) {
    public record Profile(
            String displayName,
            String email,
            String phone
    ) {}
}

