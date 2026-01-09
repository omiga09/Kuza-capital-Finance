package Kuza.Capital.Finance.common.auth.services.command;

import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.PermissionResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RoleResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Permission;
import Kuza.Capital.Finance.common.auth.entities.Role;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.mapper.command.PermissionCommandMapper;
import Kuza.Capital.Finance.common.auth.mapper.command.RoleCommandMapper;
import Kuza.Capital.Finance.common.auth.mapper.command.SuperAdminCommandMapper;
import Kuza.Capital.Finance.common.auth.repositories.OtpRepository;
import Kuza.Capital.Finance.common.auth.repositories.PermissionRepository;
import Kuza.Capital.Finance.common.auth.repositories.RoleRepository;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.common.configuration.service.EmailService;
import Kuza.Capital.Finance.common.configuration.service.OtpService;
import Kuza.Capital.Finance.common.enums.EntitySubRole;
import Kuza.Capital.Finance.common.enums.UserType;
import Kuza.Capital.Finance.security.jwtUtil.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static Kuza.Capital.Finance.common.auth.config.AppUtils.generatePassword;

@Service
@RequiredArgsConstructor
public class SuperAdminCommandServiceImpl implements SuperAdminCommandService {


    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final SuperAdminCommandMapper mapper;
    private final EmailService emailService;
    private final OtpService otpService;
    private final JwtUtil jwtUtil;
    private final OtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermissionCommandMapper permissionCommandMapper;
    private final RoleCommandMapper roleCommandMapper;

    @Override
    public UserResponseDto createUser(CreateUserRequestDto request) {
        Set<Role> roles = request.roles().stream()
                .map(roleId -> roleRepository.findById(roleId)
                        .orElseThrow(() -> new RuntimeException("Role not found with ID: " + roleId)))
                .collect(Collectors.toSet());

        String rawPassword = generatePassword(8);
        String encodedPassword = passwordEncoder.encode(rawPassword);

        User user = User.builder()
                .email(request.email())
                .firstName(request.firstName())
                .lastName(request.lastName())
                .phone(request.phone())
                .password(encodedPassword)
                .isPasswordExpired(false)
                .expiryDate(LocalDate.now())
                .userType(request.userType() != null ? request.userType() : UserType.ENTITY)
                .isAccountActive(true)
                .isEmailVerified(false)
                .password_attempts(0)
                .isAccountLocked(false)
                .roles(roles)
                .entityType(request.entityType())
                .subRole(request.subRole() != null ? request.subRole() : EntitySubRole.KUZA_REGISTER)
                .build();

        User saved = userRepository.saveAndFlush(user);

        String loginUrl = "https://vendors.tiketika.co.tz/login";
        String body = "Hello " + request.firstName() + ",\n\n" +
                "Your account is approved.\n" +
                "Temporary password: " + rawPassword + "\n" +
                "Login here: " + loginUrl + "\n\n" +
                "Password will expire on first login. You must verify email via OTP.";
        emailService.sendEmail(request.email(), "Your Tiketika Account is Ready", body);

        return mapper.toUserResponse(saved);
    }

    public UserResponseDto login(LoginRequestDto req) {
        User user = (User) userRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid email or password");
        }
        if (!user.isAccountActive() || user.isAccountLocked()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is inactive or locked");
        }


        otpService.generateAndSendOtp(user);
        return mapper.toUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponseDto verifyOtp(User user, String code) {
        return otpRepository.findByUserAndCode(user, code)
                .filter(otp -> !otp.isVerified())
                .filter(otp -> otp.getExpiryTime() >= System.currentTimeMillis())
                .map(otp -> {
                    otp.setVerified(true);
                    otpRepository.save(otp);

                    user.setEmailVerified(true);
                    userRepository.save(user);

                    String displayName = user.getFirstName() + " " + user.getLastName();
                    UserResponseDto.Profile profile = new UserResponseDto.Profile(
                            displayName,
                            user.getEmail(),
                            user.getPhone()
                    );
                    List<String> roles = List.of(user.getUserType().name());

                    UserType type = user.getUserType();
                    if (type == null) {
                        throw new IllegalStateException("User type is null");
                    }

                    switch (type) {
                        case SUPER_ADMIN, ADMIN,ENTITY -> {
                            User entity = userRepository.findById(user.getId())
                                    .orElseThrow(() -> new IllegalStateException("User Entity not found"));

                            String jwt = jwtUtil.generateTokenForUserEntity(user);
                            return new UserResponseDto(
                                    profile,
                                    roles,
                                    Map.of("token", jwt)
                            );
                        }
                        default -> throw new IllegalStateException("Unexpected user type: " + type);
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));
    }


    @Override
    public RoleResponseDto assignPermissionsToRole(Long roleId, Set<String> permissionNames) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        Set<Permission> permissions = permissionNames.stream()
                .map(name -> permissionRepository.findFirstByName(name)
                        .orElseThrow(() -> new RuntimeException("Permission not found: " + name)))
                .collect(Collectors.toSet());

        role.getPermissions().addAll(permissions);
        Role saved = roleRepository.save(role);

        return mapper.toRoleResponse(saved);
    }

    @Override
    public UserResponseDto assignRolesToUserEntity(Long entityId, Set<String> roleNames) {
        User userEntity = userRepository.findById(entityId)
                .orElseThrow(() -> new RuntimeException("UserEntity not found"));

        Set<Role> roles = roleNames.stream()
                .map(name -> roleRepository.findFirstByName(name)
                        .orElseThrow(() -> new RuntimeException("Role not found: " + name)))
                .collect(Collectors.toSet());

        userEntity.setRoles(roles);
        User saved = userRepository.save(userEntity);

        return mapper.toUserResponse(saved);
    }


    @Override
    public PermissionResponseDto createPermission(CreatePermissionRequestDto request) {
        Permission permission = permissionCommandMapper.toEntity(request);
        Permission saved = permissionRepository.save(permission);
        return permissionCommandMapper.toResponse(saved);
    }

    @Override
    public PermissionResponseDto updatePermission(Long id, PermissionUpdateRequestDto request) {
        Permission existing = permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found"));

        permissionCommandMapper.updateEntity(request, existing);
        Permission saved = permissionRepository.save(existing);

        return permissionCommandMapper.toResponse(saved);
    }

    @Override
    public void deletePermission(Long id) {
        if (!permissionRepository.existsById(id)) {
            throw new RuntimeException("Permission not found");
        }
        permissionRepository.deleteById(id);
    }


    @Override
    public RoleResponseDto createRole(CreateRoleRequestDto request) {
        Optional<Role> existing = roleRepository.findFirstByNameAndEntityType(
                request.name(), request.entityType()
        );
        if (existing.isPresent()) {
            throw new RuntimeException("Role already exists: " + request.name() + "-" + request.entityType());
        }

        Role role = roleCommandMapper.toEntity(request);
        Role savedRole = roleRepository.save(role);

        if (request.permissionIds() != null && !request.permissionIds().isEmpty()) {
            savedRole.setPermissions(new HashSet<>(permissionRepository.findAllById(request.permissionIds())));
            savedRole = roleRepository.save(savedRole);
        }

        return roleCommandMapper.toResponse(savedRole);
    }

    @Override
    public RoleResponseDto updateRole(Long id, UpdateRoleRequestDto request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found"));

        roleCommandMapper.updateEntity(request, role);

        if (request.permissionIds() != null && !request.permissionIds().isEmpty()) {
            role.setPermissions(new HashSet<>(permissionRepository.findAllById(request.permissionIds())));
        } else {
            role.setPermissions(new HashSet<>());
        }

        Role saved = roleRepository.save(role);
        return roleCommandMapper.toResponse(saved);
    }

    @Override
    public void deleteRole(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException("Role not found");
        }
        roleRepository.deleteById(id);
    }
}


