package Kuza.Capital.Finance.common.auth.entities;

import Kuza.Capital.Finance.common.configuration.auditing.BaseAuditable;
import Kuza.Capital.Finance.common.enums.EntitySubRole;
import Kuza.Capital.Finance.common.enums.EntityType;
import Kuza.Capital.Finance.common.enums.UserType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Builder
@Getter
@Setter
@Table(
        name = "app_user",
        indexes = {
                @Index(name = "idx_user_email", columnList = "email"),
                @Index(name = "idx_user_phone", columnList = "phone"),
                @Index(name = "idx_user_is_active", columnList = "is_account_active")
        }
)

@AllArgsConstructor
@NoArgsConstructor
public class User extends BaseAuditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 50)
    @Column(name = "first_name")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 50)
    @Column(name = "last_name")
    private String lastName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "\\d{10,15}", message = "Phone must be 10 - 15 digits")
    @Column(unique = true)
    private String phone;

    @Enumerated(EnumType.STRING)
    @NotNull
    @Column(name = "user_type")
    private UserType userType;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type")
    private EntityType entityType;

    @Enumerated(EnumType.STRING)
    @Column(name = "sub_role")
    private EntitySubRole subRole;

    @Column(name = "is_email_verified")
    private boolean isEmailVerified = false;

    @Column(name = "is_account_active")
    private boolean isAccountActive = true;

    @Min(value = 0)
    private int password_attempts;

    @NotBlank(message = "Password is required")
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    @Column(name = "is_account_locked")
    private boolean isAccountLocked = false;

    @Column(name = "is_password_expired")
    private boolean isPasswordExpired = false;

    @Column(name = "password_changed_at")
    private Instant passwordChangedAt;

    private LocalDate expiryDate;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "app_user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

}
