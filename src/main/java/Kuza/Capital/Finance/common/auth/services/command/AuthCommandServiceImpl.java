package Kuza.Capital.Finance.common.auth.services.command;


import Kuza.Capital.Finance.common.auth.config.PasswordPolicy;
import Kuza.Capital.Finance.common.auth.dto.command.*;
import Kuza.Capital.Finance.common.auth.dto.query.LoginResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.RegisterResponseDto;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Otp;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.exception.PasswordExpiredException;
import Kuza.Capital.Finance.common.auth.mapper.command.UserCommandMapper;
import Kuza.Capital.Finance.common.auth.mapper.query.UserQueryMapper;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.common.configuration.service.EmailService;
import Kuza.Capital.Finance.common.configuration.service.OtpService;
import Kuza.Capital.Finance.common.enums.EntitySubRole;
import Kuza.Capital.Finance.common.enums.EntityType;
import Kuza.Capital.Finance.common.enums.UserType;
import Kuza.Capital.Finance.security.jwtUtil.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthCommandServiceImpl implements AuthCommandService {

    private final UserRepository userRepository;
    private final OtpService otpService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final UserCommandMapper userCommandMapper;
    private final UserQueryMapper userQueryMapper;
    private final JwtUtil jwtUtil;

    public LoginResponseDto login(LoginRequestDto req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.isAccountActive()) {
            throw new IllegalArgumentException("Account is deleted or inactive. Please register again.");
        }
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        User userEntity = userRepository.findById(user.getId()).orElse(null);

        switch (user.getUserType()) {
            case ENTITY, ENTITY_OWNER, SUPER_ADMIN -> {
                if (user.isPasswordExpired() ||
                        (user.getExpiryDate() != null && user.getExpiryDate().isBefore(LocalDate.now()))) {
                    throw new PasswordExpiredException("Your password has expired. Please reset your password to continue.");
                }
                otpService.generateAndSendOtpEmailOnly(user);
                return userQueryMapper.toLoginResponse(user, null);
            }
            default -> throw new IllegalArgumentException("Unsupported user type for login");
        }
    }

    @Override
    public void changePasswordByEmailAndOldPassword(String email, String oldPwd, String newPwd) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));

        if (!passwordEncoder.matches(oldPwd, user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password incorrect");

        if (!PasswordPolicy.isStrong(newPwd))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password does not meet policy");

        if (passwordEncoder.matches(newPwd, user.getPassword()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password must be different from old password");

        user.setPassword(passwordEncoder.encode(newPwd));
        user.setPasswordExpired(false);
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);
    }

    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));
        otpService.generateAndSendOtp(user);
    }

    @Override
    public void confirmPasswordReset(String email, String otp, String newPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));

        UserResponseDto res = otpService.verifyOtp(user, otp);
        if (res == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired OTP");
        }

        String encoded = passwordEncoder.encode(newPassword);

        user.setPassword(encoded);
        user.setExpiryDate(LocalDate.now().plusDays(90));
        user.setPasswordExpired(false);
        userRepository.save(user);

    }

    public UserResponseDto confirmDeletion(OtpVerifyRequestDto req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));


        UserResponseDto verified = otpService.verifyOtp(user, req.otp());

        user.setAccountActive(false);
        userRepository.save(user);


        String displayName = user.getFirstName() + " " + user.getLastName();
        UserResponseDto.Profile profile = new UserResponseDto.Profile(
                displayName,
                user.getEmail(),
                user.getPhone()
        );


        return new UserResponseDto(
                profile,
                List.of(user.getUserType().name()),
                Map.of("message", "Account deleted successfully")
        );
    }

    public void deleteAccount(Authentication auth) {
        String email = auth.getName();
        User user = (User) userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        otpService.generateAndSendOtpEmailOnly(user);

        if (user.getUserType() != UserType.ENTITY) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only customers may request delete");
        }

        user.setAccountActive(false);
        userRepository.save(user);
    }

    @Override
    public UserCreateRequestDto editProfile(Authentication auth, ProfileEditRequestDto req) {
        String email = auth.getName();
        User user = (User) userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));

        userCommandMapper.updateEntity(req, user);
        userRepository.save(user);

        return userCommandMapper.toUserCreateCommand(user);
    }

    private UserCreateRequestDto mapToDto(User user) {
        return new UserCreateRequestDto(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhone(),
                user.getUserType()
        );
    }

    public void resendOtp(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.isEmailVerified()) {
            throw new IllegalStateException("Email already verified");
        }

        otpService.generateAndSendOtpEmailOnly(user);
    }

}
