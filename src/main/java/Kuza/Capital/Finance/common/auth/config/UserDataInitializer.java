package Kuza.Capital.Finance.common.auth.config;


import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.PermissionRepository;
import Kuza.Capital.Finance.common.auth.repositories.RoleRepository;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.common.enums.EntityType;
import Kuza.Capital.Finance.common.enums.UserType;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class UserDataInitializer {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {

        List<String> permissionNames = List.of(
                "USER_MANAGEMENT", "ROLE_MANAGEMENT", "PERMISSION_MANAGEMENT",
                "PRODUCT_CREATE", "PRODUCT_VIEW", "PRODUCT_UPDATE", "PRODUCT_DELETE",
                "CLIENT_CREATE", "CLIENT_VIEW", "CLIENT_UPDATE", "CLIENT_VERIFY", "CLIENT_ACTIVATE",
                "LOAN_INITIATE", "LOAN_APPROVE", "LOAN_DISBURSE", "LOAN_RESTRUCTURE", "LOAN_CLOSE",
                "VIEW_ALL_LOANS", "VIEW_DASHBOARD", "GENERATE_REPORTS",
                "EVENT_CREATE", "EVENT_VIEW", "EVENT_UPDATE",
                "BUS_CREATE", "BUS_VIEW", "BUS_UPDATE",
                "TOUR_CREATE", "TOUR_VIEW", "TOUR_UPDATE",
                "HOTSPOT_CREATE", "HOTSPOT_VIEW", "HOTSPOT_UPDATE"
        );

        for (String permName : permissionNames) {
            permissionRepository.findFirstByName(permName)
                    .orElseGet(() -> {
                        Permission p = new Permission();
                        p.setName(permName);
                        p.setMethod("AUTO_" + permName);
                        p.setEndpoint("/" + permName.toLowerCase().replace("_", "-"));
                        p.setDescription("Auto-created permission: " + permName);
                        return permissionRepository.save(p);
                    });
        }

        Role superAdminRole = roleRepository.findFirstByName("SUPER_ADMIN").orElse(null);
        if (superAdminRole == null) {
            superAdminRole = new Role();
            superAdminRole.setName("SUPER_ADMIN");
            superAdminRole.setEntityType(EntityType.KUZA_SOKONI);
            superAdminRole.setPermissions(new HashSet<>(permissionRepository.findAll()));
            superAdminRole = roleRepository.save(superAdminRole);
        }

        roleRepository.findFirstByName("ENTITY")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("ENTITY");
                    r.setEntityType(EntityType.KUZA_SOKONI);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("PRODUCT_CREATE").orElseThrow(),
                            permissionRepository.findFirstByName("PRODUCT_VIEW").orElseThrow(),
                            permissionRepository.findFirstByName("PRODUCT_UPDATE").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });

        roleRepository.findFirstByName("CUSTOMER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("CUSTOMER");
                    r.setEntityType(EntityType.KUZA_SOKONI);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("PRODUCT_VIEW").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });

        List<User> admins = userRepository.findAllByEmail("ramadhaniomary3000@gmail.com");
        if (admins.isEmpty()) {
            User superAdmin = new User();
            superAdmin.setFirstName("Super");
            superAdmin.setLastName("Admin");
            superAdmin.setEmail("ramadhaniomary3000@gmail.com");
            superAdmin.setPhone("255699228079");
            superAdmin.setUserType(UserType.SUPER_ADMIN);
            superAdmin.setPassword(passwordEncoder.encode("123456"));
            superAdmin.setAccountActive(true);
            superAdmin.setEmailVerified(true);


            User savedUser = userRepository.save(superAdmin);

        } else {
            User superAdmin = admins.get(0);
            superAdmin.setAccountActive(true);
            superAdmin.setEmailVerified(true);
            userRepository.save(superAdmin);
        }

        roleRepository.findFirstByName("EVENT_OWNER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("EVENT_OWNER");
                    r.setEntityType(EntityType.KUZA_SOKONI);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("EVENT_CREATE").orElseThrow(),
                            permissionRepository.findFirstByName("EVENT_VIEW").orElseThrow(),
                            permissionRepository.findFirstByName("EVENT_UPDATE").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });

        roleRepository.findFirstByName("BUS_OWNER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("BUS_OWNER");
                    r.setEntityType(EntityType.KUZA_BODA);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("BUS_CREATE").orElseThrow(),
                            permissionRepository.findFirstByName("BUS_VIEW").orElseThrow(),
                            permissionRepository.findFirstByName("BUS_UPDATE").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });


        roleRepository.findFirstByName("TOUR_OWNER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("TOUR_OWNER");
                    r.setEntityType(EntityType.KUZA_KILIMO);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("TOUR_CREATE").orElseThrow(),
                            permissionRepository.findFirstByName("TOUR_VIEW").orElseThrow(),
                            permissionRepository.findFirstByName("TOUR_UPDATE").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });

        roleRepository.findFirstByName("HOTSPOT_OWNER")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName("HOTSPOT_OWNER");
                    r.setEntityType(EntityType.KUZA_SIMU);
                    r.setPermissions(new HashSet<>(Set.of(
                            permissionRepository.findFirstByName("HOTSPOT_CREATE").orElseThrow(),
                            permissionRepository.findFirstByName("HOTSPOT_VIEW").orElseThrow(),
                            permissionRepository.findFirstByName("HOTSPOT_UPDATE").orElseThrow()
                    )));
                    return roleRepository.save(r);
                });
    }
}
