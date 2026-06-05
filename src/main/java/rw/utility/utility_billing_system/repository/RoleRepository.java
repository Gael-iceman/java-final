package rw.utility.utility_billing_system.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.model.Role;
import rw.utility.utility_billing_system.security.RoleName;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
