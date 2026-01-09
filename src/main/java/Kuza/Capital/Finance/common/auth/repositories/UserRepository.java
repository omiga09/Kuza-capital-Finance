package Kuza.Capital.Finance.common.auth.repositories;

import Kuza.Capital.Finance.common.auth.entities.User;
import Kuza.Capital.Finance.common.auth.projections.UserProfileProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);
    List<User> findAllByEmail(String email);
    boolean existsByEmail(String email);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);


    @Query(
            "SELECT u.firstName AS " +
                    "firstName, u.lastName AS" +
                    " lastName, u.email AS email, " +
                    "u.phone AS phone, " +
                    "u.userType AS " +
                    "userType FROM " +
                    "User u WHERE " +
                    "u.email = :email"
    )
    Optional<UserProfileProjection> findUserSummaryByEmail(String email);
}