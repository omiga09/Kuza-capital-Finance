package Kuza.Capital.Finance.common.auth.repositories;

import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.enums.EntityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findFirstByName(String name);
    Role findByName(String name);
    Optional<Role> findById(Long id);
    Optional<Role> findFirstByNameAndEntityType(String name, EntityType entityType);

}
