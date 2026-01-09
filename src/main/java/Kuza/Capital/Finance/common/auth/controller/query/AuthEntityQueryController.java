package Kuza.Capital.Finance.common.auth.controller.query;

import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.services.query.AuthQueryService;
import Kuza.Capital.Finance.common.configuration.response.StandardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/entity")
@RequiredArgsConstructor
public class AuthEntityQueryController {

    private final AuthQueryService userService;

    @GetMapping("/profile")
    @PreAuthorize("isAuthenticated()")
    public StandardResponse<UserResponseDto> getMyProfile(Authentication auth) {
        UserResponseDto response = userService.getMyProfile(auth);
        return StandardResponse.success(
                200,
                "Profile fetched successfully",
                "/auth/me",
                response
        );
    }
}
