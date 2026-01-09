package Kuza.Capital.Finance.common.auth.services.query;

import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.configuration.response.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SuperAdminQueryService {
    PageResponse<PermissionResponseDto> getAllPermissions(Pageable pageable);
    PermissionResponseDto getById(Long id);
    Page<RoleResponseDto> getAllRoles(Pageable pageable);
    RoleResponseDto getRoleById(Long id);
}
