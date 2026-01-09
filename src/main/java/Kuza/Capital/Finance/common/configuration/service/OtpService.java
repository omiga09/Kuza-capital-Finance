package Kuza.Capital.Finance.common.configuration.service;


import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.Otp;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.OtpRepository;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.common.enums.UserType;
import Kuza.Capital.Finance.security.jwtUtil.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final SmsService smsService;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;

    private static final long OTP_EXPIRY_MINUTES = 3;
    private static final int OTP_LENGTH = 6;

    public Otp generateAndSendOtp(User user) {
        String otpCode = generateRandomOtp();

        Otp otp = otpRepository.findByUser(user).orElse(new Otp());
        otp.setUser(user);
        otp.setCode(otpCode);
        otp.setExpiryTime(System.currentTimeMillis() + OTP_EXPIRY_MINUTES * 60 * 1000);
        otp.setVerified(false);
        otpRepository.save(otp);

        String message = "Your Tiketika verification OTP is " + otpCode + ". Valid for 3 minutes.";

        if (user.getPhone() != null && !user.getPhone().isBlank()) {
            try {
                smsService.sendSms(user.getPhone(), message);
                log.info("Verification OTP sent via SMS to: {}", user.getPhone());
            } catch (Exception e) {
                log.error("Failed to send SMS to {}: {}", user.getPhone(), e.getMessage());
            }
        }

        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            try {
                emailService.sendEmail(user.getEmail(), "Verify your Tiketika Account", message);
                log.info("Verification OTP sent via EMAIL to: {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send email to {}: {}", user.getEmail(), e.getMessage(), e);
            }
        }

        return otp;
    }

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
                        case SUPER_ADMIN, ADMIN, ENTITY -> {
                            User entity = userRepository.findById(user.getId())
                                    .orElseThrow(() -> new IllegalStateException("User Entity not found"));


                            String jwt = jwtUtil.generateTokenForUserEntity(user);

                            return new UserResponseDto(
                                    profile,
                                    Collections.singletonList(entity.getSubRole().name()),
                                    Map.of("token", jwt)
                            );
                        }
                        default -> throw new IllegalStateException("Unexpected user type: " + type);
                    }
                })
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired OTP"));
    }

    public Otp generateAndSendOtpEmailOnly(User user) {
        String otpCode = generateRandomOtp();

        Otp otp = otpRepository.findByUser(user).orElse(new Otp());
        otp.setUser(user);
        otp.setCode(otpCode);
        otp.setExpiryTime(System.currentTimeMillis() + OTP_EXPIRY_MINUTES * 60 * 1000);
        otp.setVerified(false);
        otpRepository.save(otp);

        String message = "Your Tiketika verification OTP is " + otpCode + ". Valid for 3 minutes.";

        if (user.getEmail() != null && !user.getEmail().isBlank()) {
            try {
                emailService.sendEmail(
                        user.getEmail(),
                        "Verify your Tiketika Account",
                        message
                );
                log.info("Verification OTP sent via EMAIL ONLY to {}", user.getEmail());
            } catch (Exception e) {
                log.error("Failed to send OTP email to: {}", user.getEmail(), e);
                throw new RuntimeException("Failed to send OTP via email", e);
            }
        } else {
            throw new RuntimeException("User has no email address");
        }
        return otp;
    }


    private String generateRandomOtp() {
        int otp = ThreadLocalRandom.current().nextInt(1_000_000);
        return String.format("%0" + OTP_LENGTH + "d", otp);
    }
}
