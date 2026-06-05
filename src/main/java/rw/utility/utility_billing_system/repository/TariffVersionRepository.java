package rw.utility.utility_billing_system.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.meter.MeterType;
import rw.utility.utility_billing_system.model.TariffVersion;

public interface TariffVersionRepository extends JpaRepository<TariffVersion, Long> {
    List<TariffVersion> findAllByOrderByEffectiveFromDescVersionNumberDesc();
    Optional<TariffVersion> findTopByMeterTypeAndEffectiveFromLessThanEqualOrderByEffectiveFromDescVersionNumberDesc(
            MeterType meterType, LocalDate date);
}
