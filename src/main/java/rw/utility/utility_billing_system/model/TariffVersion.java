package rw.utility.utility_billing_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import rw.utility.utility_billing_system.meter.MeterType;
import rw.utility.utility_billing_system.tariff.TariffType;

@Getter
@Setter
@Entity
@Table(
        name = "tariff_versions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"meter_type", "version_number"})
)
public class TariffVersion extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MeterType meterType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TariffType tariffType;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal fixedServiceCharge;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal vatPercent;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal latePenaltyPercent;

    @Column(nullable = false)
    private Integer paymentDueDays = 15;

    @Column(nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;
}
