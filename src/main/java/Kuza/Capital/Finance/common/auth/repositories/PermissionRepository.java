package Kuza.Capital.Finance.common.auth.repositories;

import Kuza.Capital.Finance.common.auth.entities.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findFirstByName(String name);
    Optional<Permission> findById(Long id);

}
