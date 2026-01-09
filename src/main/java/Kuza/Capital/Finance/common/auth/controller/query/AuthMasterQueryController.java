package Kuza.Capital.Finance.common.auth.controller.query;

import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.services.query.AuthQueryService;
import Kuza.Capital.Finance.common.auth.services.query.SuperAdminQueryService;
import Kuza.Capital.Finance.common.configuration.response.PageResponse;
import Kuza.Capital.Finance.common.configuration.response.StandardResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/master")
@RequiredArgsConstructor
public class AuthMasterQueryController {

    private final SuperAdminQueryService superAdminQueryService;
    private final AuthQueryService userService;


    @GetMapping("/permissions")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<PageResponse<PermissionResponseDto>> getAllPermissions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return StandardResponse.success(
                200,
                "Permissions fetched successfully",
                "/permissions",
                superAdminQueryService.getAllPermissions(pageable)
        );
    }

    @GetMapping("/permissions/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<PermissionResponseDto> getByPermissionId(@Valid @PathVariable Long id) {
        PermissionResponseDto dto = superAdminQueryService.getById(id);
        return StandardResponse.success(
                200,
                "Permission fetched successfully",
                "/permissions/" + id,
                dto
        );
    }


    @GetMapping("/roles")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<PageResponse<RoleResponseDto>> getAllRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {

        Pageable pageable = PageRequest.of(page, size);
        Page<RoleResponseDto> rolePage = superAdminQueryService.getAllRoles(pageable);

        PageResponse<RoleResponseDto> pageResponse = new PageResponse<>(
                rolePage.getContent(),
                rolePage.getNumber(),
                rolePage.getSize(),
                rolePage.getTotalElements(),
                rolePage.getTotalPages(),
                rolePage.isFirst(),
                rolePage.isLast(),
                rolePage.hasNext(),
                rolePage.hasPrevious(),
                java.util.stream.IntStream.rangeClosed(1, rolePage.getTotalPages())
                        .boxed()
                        .toList()
        );
        return StandardResponse.success(
                200,
                "Roles fetched successfully",
                "/roles",
                pageResponse
        );
    }

    @GetMapping("/roles/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public StandardResponse<RoleResponseDto> getRoleById(@Valid @PathVariable Long id) {
        RoleResponseDto dto = superAdminQueryService.getRoleById(id);
        return StandardResponse.success(
                200,
                "Role fetched successfully",
                "/roles/" + id,
                dto
        );
    }
}
