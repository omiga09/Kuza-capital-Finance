package Kuza.Capital.Finance.common.auth.services.query;

import Kuza.Capital.Finance.common.auth.dto.query.UserResponseDto;
import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.mapper.query.UserQueryMapper;
import Kuza.Capital.Finance.common.auth.projections.UserProfileProjection;
import Kuza.Capital.Finance.common.auth.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;


@Service
@AllArgsConstructor
public class AuthQueryServiceImpl implements AuthQueryService {

    private final UserRepository userRepository;
    private final UserQueryMapper mapper;

    @Override
    public UserResponseDto getMyProfile(Authentication auth) {
        if (auth == null || auth.getPrincipal() == null) {
            throw new IllegalArgumentException("User is not authenticated");
        }

        String email = auth.getName();

        UserProfileProjection projection = userRepository.findUserSummaryByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        UserResponseDto.Profile profile = new UserResponseDto.Profile(
                projection.getFirstName() + " " + projection.getLastName(),
                projection.getEmail(),
                projection.getPhone()
        );

        return new UserResponseDto(
                profile,
                List.of(projection.getUserType().name()),
                Map.of("message", "Profile fetched successfully")
        );

    }


    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}

