package Kuza.Capital.Finance.common.configuration.service;


import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import Kuza.Capital.Finance.security.jwtUtil.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = (User) userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return buildUserDetails(user);
    }

    public CustomUserDetails buildUserDetails(User user) {
        return new CustomUserDetails(
                user.getId(),
                user.getEmail(),
                user.getSubRole() != null ? user.getSubRole().name() : null,
                user.getPassword(), // encoded password
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getUserType().name()))
        );
    }

}
