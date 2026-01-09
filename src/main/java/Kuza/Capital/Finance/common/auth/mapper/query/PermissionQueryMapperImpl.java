package Kuza.Capital.Finance.common.auth.mapper.query;

import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import org.springframework.stereotype.Component;

@Component
public class PermissionQueryMapperImpl implements PermissionQueryMapper {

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
}
