package rw.utility.utility_billing_system.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    java.util.List<Customer> findAllByOrderByIdDesc();
    java.util.List<Customer> findByStatusOrderByIdAsc(Status status);
    boolean existsByNationalId(String nationalId);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(String phoneNumber);
    Optional<Customer> findByNationalId(String nationalId);
    Optional<Customer> findByEmail(String email);
    Optional<Customer> findByPhoneNumber(String phoneNumber);
}
