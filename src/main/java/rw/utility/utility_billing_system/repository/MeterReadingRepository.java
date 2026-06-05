package rw.utility.utility_billing_system.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import rw.utility.utility_billing_system.model.MeterReading;

public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    boolean existsByMeterIdAndReadingMonthAndReadingYear(Long meterId, Integer readingMonth, Integer readingYear);
    List<MeterReading> findAllByOrderByReadingDateDescIdDesc();
}
