package rw.utility.utility_billing_system.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import rw.utility.utility_billing_system.model.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerIdOrderByCreatedAtDescIdDesc(Long customerId);
    java.util.Optional<Notification> findTopByCustomerIdAndBillIdOrderByCreatedAtDescIdDesc(Long customerId, Long billId);
}
