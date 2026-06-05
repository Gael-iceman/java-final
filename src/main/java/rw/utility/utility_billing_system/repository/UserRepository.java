package rw.utility.utility_billing_system.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.model.AppUser;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    java.util.List<AppUser> findAllByOrderByIdAsc();
    Optional<AppUser> findByEmail(String email);
    Optional<AppUser> findByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
}
