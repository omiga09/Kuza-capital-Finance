package Kuza.Capital.Finance.common.auth.controller.command;

import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.services.command.AuthCommandService;
import Kuza.Capital.Finance.common.auth.services.command.SuperAdminCommandService;
import Kuza.Capital.Finance.common.auth.services.query.AuthQueryService;
import Kuza.Capital.Finance.common.configuration.response.StandardResponse;
import Kuza.Capital.Finance.common.configuration.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/master")
@RequiredArgsConstructor
public class AuthMasterCommandController {

    private final SuperAdminCommandService superAdminService;
    private final SuperAdminCommandService superAdminCommandService;
    private final AuthCommandService userCommandService;
    private final AuthCommandService userService;
    private final AuthQueryService userQueryService;
    private final OtpService otpService;


    @PostMapping("/login")
    public StandardResponse<LoginResponseDto> loginEntity(@RequestBody LoginRequestDto req) {
        LoginResponseDto responseDto = userCommandService.login(req);
        String msg = (responseDto.token() != null) ? "Login successful" : "OTP sent to your email. Please verify to continue.";
        return StandardResponse.success(
                200,
                msg, "/auth/login/entity",
                responseDto );
    }

    @PostMapping("/change-password")
    public StandardResponse<String> changePassword(@Valid @RequestBody ChangePasswordRequestDto req) {
        userCommandService.changePasswordByEmailAndOldPassword(req.email(), req.oldPassword(), req.newPassword());
        return StandardResponse.success(200,
                "Password changed successfully",
                "/auth/change-password",
                "Password changed");
    }

    @PostMapping("/password-reset/request")
    public StandardResponse<String> requestReset(@Valid @RequestBody ResetPasswordRequestDto req) {
        userCommandService.requestPasswordReset(req.email());
        return StandardResponse.success(200,
                "OTP sent successfully",
                "/auth/password-reset/request",
                "OTP sent");
    }

    @PostMapping("/password-reset/confirm")
    public StandardResponse<String> confirmReset(@Valid @RequestBody PasswordResetRequestDto req) {
        userCommandService.confirmPasswordReset(req.email(), req.otp(), req.newPassword());
        return StandardResponse.success(200,
                "Password updated successfully",
                "/auth/password-reset/confirm",
                "Password updated");
    }

    @PostMapping("/verify-otp")
    public StandardResponse<UserResponseDto> verifyOtp(@RequestBody @Valid OtpVerifyRequestDto request) {
        User user = (User) userQueryService.getUserByEmail(request.email());
        UserResponseDto response = otpService.verifyOtp(user, request.otp());

        return StandardResponse.success(
                200,
                "OTP verified successfully",
                "/auth/verify-otp",
                response
        );
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<StandardResponse<Object>> resendOtp(@RequestBody ResendOtpRequestDto request) {
        try {
            userCommandService.resendOtp(request.email());

            return ResponseEntity.ok(
                    StandardResponse.success(
                            HttpStatus.OK.value(),
                            "OTP resent successfully. Please check your email.",
                            "/auth/resend-otp",
                            null
                    )
            );
        } catch (IllegalStateException ex) {
            return ResponseEntity.badRequest().body(
                    StandardResponse.error(
                            HttpStatus.BAD_REQUEST.value(),
                            ex.getMessage(),
                            "/auth/resend-otp"
                    )
            );
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(
                    StandardResponse.error(
                            HttpStatus.BAD_REQUEST.value(),
                            ex.getMessage(),
                            "/auth/resend-otp"
                    )
            );
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<UserResponseDto> createUser(
            @RequestBody @Valid CreateUserRequestDto request) {
        UserResponseDto response = superAdminService.createUser(request);

        return StandardResponse.success(
                201,
                "User entity created successfully",
                "/user-entities",
                response
        );
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('ADMIN')")
    public StandardResponse<UserCreateRequestDto> editAdminProfile(
            @Valid @RequestBody ProfileEditRequestDto req,
            Authentication auth
    ) {
        UserCreateRequestDto updated = userService.editProfile(auth, req);
        return StandardResponse.success(
                200,
                "Admin profile updated successfully",
                "/auth/admin/me",
                updated
        );
    }

    @PutMapping("/{roleId}/permissions")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<RoleResponseDto> assignPermissionsToRole(
            @PathVariable Long roleId,
            @RequestBody Set<String> permissionNames) {
        RoleResponseDto response = superAdminService.assignPermissionsToRole(roleId, permissionNames);

        return StandardResponse.success(
                200,
                "Permissions assigned successfully",
                "/user-entities/" + roleId + "/permissions",
                response
        );
    }

    @PutMapping("/{entityId}/roles")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<UserResponseDto> assignRoleToUserEntity(
            @PathVariable Long entityId,
            @RequestBody Set<String> roleNames) {
        UserResponseDto response = superAdminService.assignRolesToUserEntity(entityId, roleNames);

        return StandardResponse.success(
                200,
                "Roles assigned successfully",
                "/user-entities/" + entityId + "/roles",
                response
        );
    }

    @PostMapping("/permissions")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<PermissionResponseDto> createPermission(
            @Valid @RequestBody CreatePermissionRequestDto request) {

        PermissionResponseDto response = superAdminCommandService.createPermission(request);

        return StandardResponse.success(
                200,
                "Permission created successfully",
                "/permissions",
                response
        );
    }

    @PutMapping("/permissions/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<PermissionResponseDto> updatePermission(
            @PathVariable Long id,
            @Valid @RequestBody PermissionUpdateRequestDto request) {

        PermissionResponseDto response = superAdminCommandService.updatePermission(id, request);

        return StandardResponse.success(
                200,
                "Permission updated successfully",
                "/permissions",
                response
        );
    }

    @DeleteMapping("/permissions/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<Void> deletePermission(@PathVariable Long id) {
        superAdminCommandService.deletePermission(id);
        return StandardResponse.success(
                200,
                "Permission deleted successfully",
                "/permissions",
                null
        );
    }

    @PostMapping("/roles")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<RoleResponseDto> createRole(
            @Valid @RequestBody CreateRoleRequestDto request) {

        RoleResponseDto response = superAdminCommandService.createRole(request);

        return StandardResponse.success(
                200,
                "Created Role successfully",
                "/roles",
                response
        );
    }

    @PutMapping("/roles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<RoleResponseDto> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequestDto request) {

        RoleResponseDto response = superAdminCommandService.updateRole(id, request);

        return StandardResponse.success(
                200,
                "Updated Role successfully",
                "/roles/" + id,
                response
        );
    }

    @DeleteMapping("/roles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<Void> deleteRole(@PathVariable Long id) {
        superAdminCommandService.deleteRole(id);
        return StandardResponse.success(
                200,
                "Role deleted successfully",
                "/roles/" + id,
                null
        );
    }
}
