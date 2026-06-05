package rw.utility.utility_billing_system.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.model.Bill;

public interface BillRepository extends JpaRepository<Bill, Long> {
    Optional<Bill> findByBillReference(String billReference);
    Optional<Bill> findByReadingId(Long readingId);
    List<Bill> findByCustomerIdOrderByGeneratedAtDescIdDesc(Long customerId);
    List<Bill> findAllByOrderByGeneratedAtDescIdDesc();
}
