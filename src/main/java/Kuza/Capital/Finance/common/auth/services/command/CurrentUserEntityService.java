package Kuza.Capital.Finance.common.auth.services.command;

import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.security.jwtUtil.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserEntityService {

    private final UserRepository userEntityRepository;

    public CustomUserDetails getPrincipal() {
        return (CustomUserDetails) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public User getCurrentUserEntity() {
        CustomUserDetails principal = getPrincipal();

        if (principal.getUserId() == null) {
            throw new RuntimeException("This user is not a User");
        }

        return userEntityRepository.findById(principal.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}