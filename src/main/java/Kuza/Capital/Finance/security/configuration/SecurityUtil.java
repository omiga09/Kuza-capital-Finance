package Kuza.Capital.Finance.security.configuration;


import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.common.enums.UserType;
import Kuza.Capital.Finance.security.jwtUtil.JwtUtil;
import io.jsonwebtoken.Claims;
import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Set;

@RequiredArgsConstructor
@Component
public class SecurityUtil {
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public static String getCurrentUserEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null || "anonymousUser".equals(auth.getName())) {
            throw new IllegalStateException("No authenticated user");
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails ud) return ud.getUsername();
        return String.valueOf(principal);
    }

    public User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) throw new SecurityException("Unauthenticated");
        String email = auth.getName();
        return (User) userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + email));
    }

    public  Long getCurrentTeamIdForFootball() {
        User u = getCurrentUser();


        Set<Long> teamIds= Set.of();

        if (teamIds.isEmpty()) {
            throw new SecurityException("No FOOTBALL team assignment for current user");
        }
        if (teamIds.size() > 1) {
            throw new SecurityException("Multiple FOOTBALL team assignments; context required");
        }
        return teamIds.iterator().next();
    }

    public UserType getCurrentUserType() {
        return getCurrentUser().getUserType();
    }
    public boolean isSuperAdmin() {
        return getCurrentUserType() == UserType.SUPER_ADMIN;
    }

    public boolean isAdminOrEntity() {
        UserType t = getCurrentUserType();
        return t == UserType.ADMIN || t == UserType.ENTITY;
    }

    public Long getCurrentUserEntityId(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            throw new IllegalStateException("Missing or invalid Authorization header");
        }

        String token = header.substring(7);
        Claims claims = jwtUtil.extractAllClaims(token);

        return claims.get("userEntityId", Long.class);
    }

}
