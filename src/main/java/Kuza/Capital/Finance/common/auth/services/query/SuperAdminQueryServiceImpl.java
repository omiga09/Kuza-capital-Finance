package Kuza.Capital.Finance.common.auth.services.query;

import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.auth.mapper.query.PermissionQueryMapper;
import Kuza.Capital.Finance.common.auth.mapper.query.RoleQueryMapper;
import Kuza.Capital.Finance.common.auth.repositories.PermissionRepository;
import Kuza.Capital.Finance.common.auth.repositories.RoleRepository;
import Kuza.Capital.Finance.common.configuration.response.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class SuperAdminQueryServiceImpl implements SuperAdminQueryService{


    private final PermissionRepository permissionRepository;
    private final PermissionQueryMapper mapper;
    private final RoleRepository roleRepository;
    private final RoleQueryMapper roleQueryMapper;

    @Override
    public PermissionResponseDto getById(Long id) {
        return permissionRepository.findById(id)
                .map(mapper::toResponse)
                .orElseThrow(() -> new RuntimeException("Permission not found with id " + id));
    }

    @Override
    public PageResponse<PermissionResponseDto> getAllPermissions(Pageable pageable) {
        Page<Permission> permissionPage = permissionRepository.findAll(pageable);
        Page<PermissionResponseDto> permission = permissionPage.map(mapper::toResponse);

        return new PageResponse<>(
                permission.getContent(),
                permission.getNumber(),
                permission.getSize(),
                permission.getTotalElements(),
                permission.getTotalPages(),
                permission.isFirst(),
                permission.isLast(),
                permission.hasNext(),
                permission.hasPrevious(),
                java.util.stream.IntStream.rangeClosed(1, permission.getTotalPages())
                        .boxed()
                        .toList()
        );
    }

    @Override
    public Page<RoleResponseDto> getAllRoles(Pageable pageable) {
        Page<Role> roles = roleRepository.findAll(pageable);
        return roles.map(roleQueryMapper::toResponse);
    }

    @Override
    public RoleResponseDto getRoleById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));
        return roleQueryMapper.toResponse(role);
    }
}
