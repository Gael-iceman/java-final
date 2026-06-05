package rw.utility.utility_billing_system.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.model.Payment;
import rw.utility.utility_billing_system.payment.PaymentStatus;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByBillId(Long billId);
    List<Payment> findByBillCustomerIdOrderByPaymentDateDescIdDesc(Long customerId);
    List<Payment> findByStatusOrderByPaymentDateAscIdAsc(PaymentStatus status);
    List<Payment> findAllByOrderByPaymentDateDescIdDesc();
}
