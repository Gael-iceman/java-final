package rw.utility.utility_billing_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import rw.utility.utility_billing_system.model.Meter;

public interface MeterRepository extends JpaRepository<Meter, Long> {
    boolean existsByMeterNumber(String meterNumber);
    List<Meter> findAllByOrderByIdDesc();
    List<Meter> findByCustomerIdOrderByIdDesc(Long customerId);
}
