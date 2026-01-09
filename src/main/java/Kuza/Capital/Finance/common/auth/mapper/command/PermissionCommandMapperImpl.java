package Kuza.Capital.Finance.common.auth.mapper.command;


import Kuza.Capital.Finance.common.auth.dto.command.CreatePermissionRequestDto;
import Kuza.Capital.Finance.common.auth.dto.command.PermissionUpdateRequestDto;
import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import org.springframework.stereotype.Component;

@Component
public class PermissionCommandMapperImpl implements PermissionCommandMapper {

    @Override
    public PermissionResponseDto toResponse(Permission permission) {
        if (permission == null) return null;
        return new PermissionResponseDto(
                permission.getId(),
                permission.getName(),
                permission.getMethod(),
                permission.getEndpoint(),
                permission.getDescription()
        );
    }

    @Override
    public Permission toEntity(CreatePermissionRequestDto request) {
        if (request == null) return null;
        Permission permission = new Permission();
        permission.setName(request.name());
        permission.setMethod(request.method());
        permission.setEndpoint(request.endpoint());
        permission.setDescription(request.description());
        return permission;
    }

    @Override
    public void updateEntity(PermissionUpdateRequestDto request, Permission permission) {
        if (request == null || permission == null) return;
        permission.setName(request.name());
        permission.setMethod(request.method());
        permission.setEndpoint(request.endpoint());
        permission.setDescription(request.description());
    }
}
