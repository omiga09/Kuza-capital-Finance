package Kuza.Capital.Finance.common.configuration.service;


import Kuza.Capital.Finance.common.auth.config.PasswordPolicy;
import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;


@Service
    @RequiredArgsConstructor
@Slf4j
    public class PasswordCommandService {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final OtpService otpService;

        public void changePasswordByEmailAndOldPassword(String email, String oldPwd, String newPwd) {
            User user = (User) userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));
            log.info(passwordEncoder.encode(newPwd));

            if (passwordEncoder.matches(oldPwd,user.getPassword()))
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
            User user = (User) userRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));

            otpService.generateAndSendOtp(user);
        }

    public UserResponseDto confirmPasswordReset(String email, String otp, String newPassword) {
        User user = (User) userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No account for that email"));


        UserResponseDto response = otpService.verifyOtp(user, otp);

        if (!PasswordPolicy.isStrong(newPassword)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "New password does not meet policy");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordExpired(false);
        user.setPasswordChangedAt(Instant.now());
        userRepository.save(user);

        return response;
    }
}

