package rw.utility.utility_billing_system.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import rw.utility.utility_billing_system.billing.BillStatus;
import rw.utility.utility_billing_system.payment.PaymentMethod;
import rw.utility.utility_billing_system.payment.PaymentStatus;

@Getter
@Setter
@Entity
@Table(name = "payments")
public class Payment extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amountPaid;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private PaymentMethod paymentMethod;

    @Column(nullable = false)
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private PaymentStatus status = PaymentStatus.PENDING_APPROVAL;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal previousOutstandingBalance = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal remainingOutstandingBalance = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal totalPaidSoFar = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal latePenaltyAdded = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private BillStatus billStatusAfterPayment;

    @Column(nullable = false, length = 60)
    private String paymentOutcome = "PENDING_APPROVAL";

    @Column(nullable = false, length = 500)
    private String message = "Payment submitted and waiting for finance/admin approval. Your Oustanding balance won't change until payment was approved, and if Approved, you Will recieve a notification!!";

    @Column(length = 500)
    private String rejectionReason;

    private LocalDateTime reviewedAt;
}
