package rw.utility.utility_billing_system.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.utility.utility_billing_system.billing.BillStatus;
import rw.utility.utility_billing_system.common.ApiException;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.dto.DomainDtos.BillResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.CustomerRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.CustomerResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterReadingRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterReadingResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.NotificationResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.PaymentRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.PaymentResponse;
import rw.utility.utility_billing_system.dto.DomainDtos.RejectionRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.StatusUpdateRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.TariffRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.TariffResponse;
import rw.utility.utility_billing_system.model.AppUser;
import rw.utility.utility_billing_system.model.Bill;
import rw.utility.utility_billing_system.model.Customer;
import rw.utility.utility_billing_system.model.Meter;
import rw.utility.utility_billing_system.model.MeterReading;
import rw.utility.utility_billing_system.model.Notification;
import rw.utility.utility_billing_system.model.Payment;
import rw.utility.utility_billing_system.model.TariffVersion;
import rw.utility.utility_billing_system.repository.BillRepository;
import rw.utility.utility_billing_system.repository.CustomerRepository;
import rw.utility.utility_billing_system.repository.MeterReadingRepository;
import rw.utility.utility_billing_system.repository.MeterRepository;
import rw.utility.utility_billing_system.repository.NotificationRepository;
import rw.utility.utility_billing_system.repository.PaymentRepository;
import rw.utility.utility_billing_system.repository.RoleRepository;
import rw.utility.utility_billing_system.repository.TariffVersionRepository;
import rw.utility.utility_billing_system.repository.UserRepository;
import rw.utility.utility_billing_system.payment.PaymentStatus;
import rw.utility.utility_billing_system.security.RoleName;

@Service
public class CoreDomainService {
    private static final String DEFAULT_CUSTOMER_PASSWORD = "ICEman123";
    private static final String DEFAULT_CUSTOMER_PASSWORD_HASH = "$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6";

    private final CustomerRepository customerRepository;
    private final MeterRepository meterRepository;
    private final MeterReadingRepository meterReadingRepository;
    private final TariffVersionRepository tariffVersionRepository;
    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public CoreDomainService(CustomerRepository customerRepository, MeterRepository meterRepository,
                             MeterReadingRepository meterReadingRepository, TariffVersionRepository tariffVersionRepository,
                             BillRepository billRepository, PaymentRepository paymentRepository,
                             NotificationRepository notificationRepository,
                             NotificationService notificationService,
                             UserRepository userRepository,
                             RoleRepository roleRepository) {
        this.customerRepository = customerRepository;
        this.meterRepository = meterRepository;
        this.meterReadingRepository = meterReadingRepository;
        this.tariffVersionRepository = tariffVersionRepository;
        this.billRepository = billRepository;
        this.paymentRepository = paymentRepository;
        this.notificationRepository = notificationRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        if (customerRepository.existsByNationalId(request.nationalId())) throw new ApiException("National ID already exists");
        if (customerRepository.existsByEmail(request.email())) throw new ApiException("Email already exists");
        if (customerRepository.existsByPhoneNumber(request.phoneNumber())) throw new ApiException("Phone already exists");
        if (userRepository.existsByEmail(request.email())) throw new ApiException("User email already exists");
        if (userRepository.existsByPhoneNumber(request.phoneNumber())) throw new ApiException("User phone already exists");

        String temporaryPassword = generateTemporaryPassword();
        Customer customer = new Customer();
        customer.setFullNames(request.fullNames());
        customer.setNationalId(request.nationalId());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
        customer.setAddress(request.address());
        customer.setStatus(Status.ACTIVE);
        Customer savedCustomer = customerRepository.save(customer);

        AppUser user = new AppUser();
        user.setFullNames(request.fullNames());
        user.setEmail(request.email());
        user.setPhoneNumber(request.phoneNumber());
        user.setPassword(DEFAULT_CUSTOMER_PASSWORD_HASH);
        user.setStatus(Status.ACTIVE);
        user.setRole(roleRepository.findByName(RoleName.ROLE_CUSTOMER)
                .orElseThrow(() -> new ApiException("Role not found")));
        userRepository.save(user);

        notificationService.sendAdminCreatedCustomerWelcomeEmail(
                savedCustomer.getEmail(),
                savedCustomer.getFullNames(),
                savedCustomer.getEmail(),
                temporaryPassword);

        return toCustomerResponse(savedCustomer, temporaryPassword);
    }

    public MeterResponse createMeter(MeterRequest request) {
        if (meterRepository.existsByMeterNumber(request.meterNumber())) throw new ApiException("Meter number already exists");
        if (request.installationDate().isAfter(LocalDate.now())) {
            throw new ApiException("Installation date cannot be in the future");
        }
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ApiException("Customer not found"));
        Meter meter = new Meter();
        meter.setMeterNumber(request.meterNumber());
        meter.setMeterType(request.meterType());
        meter.setInstallationDate(request.installationDate());
        meter.setCustomer(customer);
        meter.setStatus(Status.ACTIVE);
        return toMeterResponse(meterRepository.save(meter));
    }

    @Transactional
    public MeterReadingResponse captureReading(MeterReadingRequest request) {
        Meter meter = meterRepository.findById(request.meterId()).orElseThrow(() -> new ApiException("Meter not found"));
        if (meter.getStatus() != Status.ACTIVE) throw new ApiException("Cannot capture reading for inactive meter");
        if (meter.getCustomer().getStatus() != Status.ACTIVE) throw new ApiException("Inactive customers cannot receive bills");
        if (request.currentReading().compareTo(request.previousReading()) <= 0) {
            throw new ApiException("Current reading must be greater than previous reading");
        }
        LocalDate readingDate = LocalDate.now();
        int month = readingDate.getMonthValue();
        int year = readingDate.getYear();
        boolean exists = meterReadingRepository.existsByMeterIdAndReadingMonthAndReadingYear(meter.getId(), month, year);
        if (exists) throw new ApiException("Only one reading per meter per month/year is allowed");
        MeterReading reading = new MeterReading();
        reading.setMeter(meter);
        reading.setPreviousReading(request.previousReading());
        reading.setCurrentReading(request.currentReading());
        reading.setReadingDate(readingDate);
        reading.setReadingMonth(month);
        reading.setReadingYear(year);
        MeterReading savedReading = meterReadingRepository.saveAndFlush(reading);
        Bill generatedBill = billRepository.findByReadingId(savedReading.getId())
                .orElseThrow(() -> new ApiException("Bill generation trigger did not create a bill for this reading"));
        sendBillGeneratedEmailAndMarkNotification(generatedBill);
        return toMeterReadingResponse(savedReading);
    }

    public TariffResponse createTariff(TariffRequest request) {
        if (request.effectiveFrom().isBefore(LocalDate.now())) {
            throw new ApiException("New tariffs must apply to today or a future billing cycle");
        }
        TariffVersion tariff = new TariffVersion();
        tariff.setMeterType(request.meterType());
        tariff.setTariffType(request.tariffType());
        tariff.setUnitPrice(request.unitPrice());
        tariff.setFixedServiceCharge(request.fixedServiceCharge());
        tariff.setVatPercent(request.vatPercent());
        tariff.setLatePenaltyPercent(request.latePenaltyPercent());
        tariff.setPaymentDueDays(request.paymentDueDays());
        tariff.setEffectiveFrom(request.effectiveFrom());
        tariff.setVersionNumber(request.versionNumber());
        return toTariffResponse(tariffVersionRepository.save(tariff));
    }

    @Transactional
    public PaymentResponse submitCustomerPayment(PaymentRequest request) {
        Customer customer = currentCustomer();
        Bill bill = billRepository.findByBillReference(request.billReference())
                .orElseThrow(() -> new ApiException("Bill not found"));
        if (!bill.getCustomer().getId().equals(customer.getId())) {
            throw new ApiException("Customers can only pay their own bills");
        }
        if (bill.getStatus() == BillStatus.PENDING_APPROVAL) {
            throw new ApiException("Bill is waiting for approval and cannot be paid yet");
        }
        if (bill.getStatus() == BillStatus.REJECTED) {
            throw new ApiException("Rejected bills cannot be paid");
        }
        if (bill.getStatus() == BillStatus.PAID) {
            throw new ApiException("Bill is already fully paid");
        }
        BigDecimal pendingAmount = pendingPaymentsTotal(bill.getId());
        BigDecimal availableBalance = bill.getOutstandingBalance().subtract(pendingAmount).setScale(2, RoundingMode.HALF_UP);
        if (request.amountPaid().compareTo(availableBalance) > 0) {
            throw new ApiException("Payment amount cannot exceed outstanding balance minus pending payments");
        }
        Payment payment = new Payment();
        payment.setBill(bill);
        payment.setAmountPaid(request.amountPaid());
        payment.setPaymentDate(request.paymentDate());
        payment.setPaymentMethod(request.paymentMethod());
        payment.setStatus(PaymentStatus.PENDING_APPROVAL);
        payment.setPreviousOutstandingBalance(bill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP));
        payment.setRemainingOutstandingBalance(bill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP));
        payment.setTotalPaidSoFar(totalApprovedPaidForBill(bill.getId()));
        payment.setLatePenaltyAdded(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        payment.setBillStatusAfterPayment(bill.getStatus());
        payment.setPaymentOutcome("PENDING_APPROVAL");
        payment.setMessage("Payment submitted successfully and is waiting for finance/admin approval.");
        return toPaymentResponse(paymentRepository.save(payment));
    }

    @Transactional
    public PaymentResponse approvePayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ApiException("Payment not found"));
        if (payment.getStatus() != PaymentStatus.PENDING_APPROVAL) {
            throw new ApiException("Only pending payments can be approved");
        }
        Bill bill = payment.getBill();
        if (bill.getStatus() == BillStatus.PENDING_APPROVAL) {
            throw new ApiException("Bill must be approved before payment approval");
        }
        if (bill.getStatus() == BillStatus.REJECTED) {
            throw new ApiException("Cannot approve payment for a rejected bill");
        }
        if (bill.getStatus() == BillStatus.PAID) {
            throw new ApiException("Bill is already fully paid");
        }

        BigDecimal previousBalance = bill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP);
        BigDecimal penaltyAdded = applyLatePenaltyIfNeeded(bill, payment.getPaymentDate());
        BigDecimal payableBalance = bill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP);
        if (payment.getAmountPaid().compareTo(payableBalance) > 0) {
            throw new ApiException("Payment amount cannot exceed current outstanding balance");
        }

        BigDecimal newBalance = payableBalance.subtract(payment.getAmountPaid()).setScale(2, RoundingMode.HALF_UP);
        bill.setOutstandingBalance(newBalance);
        if (newBalance.compareTo(BigDecimal.ZERO) == 0) {
            bill.setStatus(BillStatus.PAID);
        } else {
            bill.setStatus(payment.getPaymentDate().isAfter(bill.getDueDate()) ? BillStatus.OVERDUE : BillStatus.PARTIALLY_PAID);
        }
        Bill savedBill = billRepository.saveAndFlush(bill);

        BigDecimal totalPaidSoFar = savedBill.getTotalAmount().subtract(savedBill.getOutstandingBalance()).setScale(2, RoundingMode.HALF_UP);
        String outcome = savedBill.getStatus() == BillStatus.PAID
                ? (penaltyAdded.compareTo(BigDecimal.ZERO) > 0 ? "FULL_PAYMENT_WITH_LATE_PENALTY" : "FULL_PAYMENT")
                : (penaltyAdded.compareTo(BigDecimal.ZERO) > 0 ? "PARTIAL_PAYMENT_WITH_LATE_PENALTY" : "PARTIAL_PAYMENT");
        String message = savedBill.getStatus() == BillStatus.PAID
                ? "Payment completed the bill. Outstanding balance is now 0.00 FRW."
                : "Payment recorded successfully. Remaining outstanding balance is "
                + savedBill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP) + " FRW.";
        if (penaltyAdded.compareTo(BigDecimal.ZERO) > 0) {
            message = "Late payment penalty of " + penaltyAdded.setScale(2, RoundingMode.HALF_UP)
                    + " FRW was applied. " + message;
        }
        payment.setStatus(PaymentStatus.APPROVED);
        payment.setReviewedAt(LocalDateTime.now());
        payment.setPreviousOutstandingBalance(previousBalance);
        payment.setRemainingOutstandingBalance(savedBill.getOutstandingBalance());
        payment.setTotalPaidSoFar(totalPaidSoFar);
        payment.setLatePenaltyAdded(penaltyAdded);
        payment.setBillStatusAfterPayment(savedBill.getStatus());
        payment.setPaymentOutcome(outcome);
        payment.setMessage(message);
        Payment savedPayment = paymentRepository.saveAndFlush(payment);

        savePaymentApprovalNotification(savedBill, savedPayment);
        boolean emailSent = notificationService.sendPaymentApprovedEmail(savedBill, savedPayment);
        markLatestNotificationSent(savedBill.getCustomer().getId(), savedBill.getId(), emailSent);

        return toPaymentResponse(savedPayment);
    }

    @Transactional
    public PaymentResponse rejectPayment(Long paymentId, RejectionRequest request) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ApiException("Payment not found"));
        if (payment.getStatus() != PaymentStatus.PENDING_APPROVAL) {
            throw new ApiException("Only pending payments can be rejected");
        }
        payment.setStatus(PaymentStatus.REJECTED);
        payment.setReviewedAt(LocalDateTime.now());
        payment.setRejectionReason(request.reason());
        payment.setPaymentOutcome("REJECTED");
        payment.setMessage("Payment was rejected: " + request.reason());
        payment.setBillStatusAfterPayment(payment.getBill().getStatus());
        return toPaymentResponse(paymentRepository.save(payment));
    }

    public List<CustomerResponse> getCustomers() {
        return customerRepository.findAllByOrderByIdDesc().stream()
                .map(this::toCustomerResponse)
                .toList();
    }

    public List<Long> getPendingCustomerApprovalIds() {
        return customerRepository.findByStatusOrderByIdAsc(Status.INACTIVE).stream()
                .map(Customer::getId)
                .toList();
    }

    @Transactional
    public CustomerResponse approveCustomer(Long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ApiException("Customer not found"));
        customer.setStatus(Status.ACTIVE);
        Customer savedCustomer = customerRepository.save(customer);

        AppUser user = userRepository.findByEmail(savedCustomer.getEmail())
                .orElseThrow(() -> new ApiException("Customer user account not found"));
        user.setStatus(Status.ACTIVE);
        userRepository.save(user);

        notificationService.sendCustomerActivatedEmail(savedCustomer.getEmail(), savedCustomer.getFullNames());
        return toCustomerResponse(savedCustomer);
    }

    @Transactional
    public CustomerResponse updateCustomerStatus(Long customerId, StatusUpdateRequest request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ApiException("Customer not found"));
        customer.setStatus(request.status());
        Customer savedCustomer = customerRepository.save(customer);
        userRepository.findByEmail(savedCustomer.getEmail()).ifPresent(user -> {
            user.setStatus(request.status());
            userRepository.save(user);
        });
        return toCustomerResponse(savedCustomer);
    }

    public List<MeterResponse> getMeters() {
        return meterRepository.findAllByOrderByIdDesc().stream()
                .map(this::toMeterResponse)
                .toList();
    }

    public List<MeterResponse> getCustomerMeters(Long customerId) {
        return meterRepository.findByCustomerIdOrderByIdDesc(customerId).stream()
                .map(this::toMeterResponse)
                .toList();
    }

    public MeterResponse updateMeterStatus(Long meterId, StatusUpdateRequest request) {
        Meter meter = meterRepository.findById(meterId)
                .orElseThrow(() -> new ApiException("Meter not found"));
        meter.setStatus(request.status());
        return toMeterResponse(meterRepository.save(meter));
    }

    public List<MeterReadingResponse> getMeterReadings() {
        return meterReadingRepository.findAllByOrderByReadingDateDescIdDesc().stream()
                .map(this::toMeterReadingResponse)
                .toList();
    }

    public List<TariffResponse> getTariffs() {
        return tariffVersionRepository.findAllByOrderByEffectiveFromDescVersionNumberDesc().stream()
                .map(this::toTariffResponse)
                .toList();
    }

    public List<BillResponse> getBills() {
        return billRepository.findAllByOrderByGeneratedAtDescIdDesc().stream()
                .map(this::toBillResponse)
                .toList();
    }

    @Transactional
    public BillResponse approveBill(Long billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ApiException("Bill not found"));
        if (bill.getStatus() != BillStatus.PENDING_APPROVAL) {
            throw new ApiException("Only pending bills can be approved");
        }
        bill.setStatus(BillStatus.APPROVED);
        return toBillResponse(billRepository.save(bill));
    }

    @Transactional
    public BillResponse rejectBill(Long billId, RejectionRequest request) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new ApiException("Bill not found"));
        if (bill.getStatus() != BillStatus.PENDING_APPROVAL) {
            throw new ApiException("Only pending bills can be rejected");
        }
        bill.setStatus(BillStatus.REJECTED);
        return toBillResponse(billRepository.save(bill));
    }

    public List<BillResponse> getCustomerBills(Long customerId) {
        assertCustomerCanAccess(customerId);
        return billRepository.findByCustomerIdOrderByGeneratedAtDescIdDesc(customerId).stream()
                .map(this::toBillResponse)
                .toList();
    }

    public List<BillResponse> getMyBills() {
        return getCustomerBills(currentCustomer().getId());
    }

    public List<PaymentResponse> getCustomerPayments(Long customerId) {
        assertCustomerCanAccess(customerId);
        return paymentRepository.findByBillCustomerIdOrderByPaymentDateDescIdDesc(customerId).stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<PaymentResponse> getMyPayments() {
        return getCustomerPayments(currentCustomer().getId());
    }

    public List<PaymentResponse> getPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDescIdDesc().stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<PaymentResponse> getPendingPaymentApprovals() {
        return paymentRepository.findByStatusOrderByPaymentDateAscIdAsc(PaymentStatus.PENDING_APPROVAL).stream()
                .map(this::toPaymentResponse)
                .toList();
    }

    public List<NotificationResponse> getCustomerNotifications(Long customerId) {
        assertCustomerCanAccess(customerId);
        return notificationRepository.findByCustomerIdOrderByCreatedAtDescIdDesc(customerId).stream()
                .map(this::toNotificationResponse)
                .toList();
    }

    public List<NotificationResponse> getMyNotifications() {
        return getCustomerNotifications(currentCustomer().getId());
    }

    private CustomerResponse toCustomerResponse(Customer customer) {
        return toCustomerResponse(customer, null);
    }

    private CustomerResponse toCustomerResponse(Customer customer, String temporaryPassword) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFullNames(),
                customer.getNationalId(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getStatus(),
                temporaryPassword
        );
    }

    private MeterResponse toMeterResponse(Meter meter) {
        return new MeterResponse(
                meter.getId(),
                meter.getMeterNumber(),
                meter.getMeterType(),
                meter.getInstallationDate(),
                meter.getStatus(),
                meter.getCustomer().getId(),
                meter.getCustomer().getFullNames()
        );
    }

    private MeterReadingResponse toMeterReadingResponse(MeterReading reading) {
        return new MeterReadingResponse(
                reading.getId(),
                reading.getMeter().getId(),
                reading.getMeter().getMeterNumber(),
                reading.getPreviousReading(),
                reading.getCurrentReading(),
                reading.getCurrentReading().subtract(reading.getPreviousReading()).setScale(2, RoundingMode.HALF_UP),
                reading.getReadingDate(),
                reading.getReadingMonth(),
                reading.getReadingYear()
        );
    }

    private TariffResponse toTariffResponse(TariffVersion tariff) {
        return new TariffResponse(
                tariff.getId(),
                tariff.getMeterType(),
                tariff.getTariffType(),
                tariff.getUnitPrice(),
                tariff.getFixedServiceCharge(),
                tariff.getVatPercent(),
                tariff.getLatePenaltyPercent(),
                tariff.getPaymentDueDays(),
                tariff.getEffectiveFrom(),
                tariff.getVersionNumber()
        );
    }

    private BillResponse toBillResponse(Bill bill) {
        return new BillResponse(
                bill.getId(),
                bill.getBillReference(),
                bill.getCustomer().getId(),
                bill.getCustomer().getFullNames(),
                bill.getMeter().getId(),
                bill.getMeter().getMeterNumber(),
                bill.getReading().getId(),
                bill.getBillingMonth(),
            bill.getBillingYear(),
            bill.getAmountBeforeTax(),
            bill.getTaxAmount(),
            bill.getTotalAmount(),
            bill.getPenaltyAmount().setScale(2, RoundingMode.HALF_UP),
            bill.getOutstandingBalance(),
            bill.getPenaltyApplied(),
            bill.getStatus(),
            bill.getGeneratedAt(),
            bill.getDueDate()
        );
    }

    private PaymentResponse toPaymentResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getBill().getId(),
                payment.getBill().getBillReference(),
                payment.getAmountPaid(),
                payment.getPaymentMethod(),
                payment.getPaymentDate(),
                payment.getPreviousOutstandingBalance().setScale(2, RoundingMode.HALF_UP),
                payment.getRemainingOutstandingBalance().setScale(2, RoundingMode.HALF_UP),
                payment.getTotalPaidSoFar().setScale(2, RoundingMode.HALF_UP),
                payment.getLatePenaltyAdded().setScale(2, RoundingMode.HALF_UP),
                payment.getBillStatusAfterPayment(),
                payment.getStatus(),
                payment.getReviewedAt(),
                payment.getRejectionReason(),
                payment.getPaymentOutcome(),
                payment.getMessage()
        );
    }

    private BigDecimal applyLatePenaltyIfNeeded(Bill bill, LocalDateTime paymentDate) {
        if (!paymentDate.isAfter(bill.getDueDate()) || Boolean.TRUE.equals(bill.getPenaltyApplied())) {
            if (paymentDate.isAfter(bill.getDueDate()) && bill.getStatus() != BillStatus.PAID) {
                bill.setStatus(BillStatus.OVERDUE);
            }
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        TariffVersion tariff = tariffVersionRepository
                .findTopByMeterTypeAndEffectiveFromLessThanEqualOrderByEffectiveFromDescVersionNumberDesc(
                        bill.getMeter().getMeterType(), bill.getReading().getReadingDate())
                .orElseThrow(() -> new ApiException("No applicable tariff found to calculate late penalty"));

        BigDecimal penaltyAmount = bill.getOutstandingBalance()
                .multiply(tariff.getLatePenaltyPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        bill.setPenaltyAmount(bill.getPenaltyAmount().add(penaltyAmount).setScale(2, RoundingMode.HALF_UP));
        bill.setTotalAmount(bill.getTotalAmount().add(penaltyAmount).setScale(2, RoundingMode.HALF_UP));
        bill.setOutstandingBalance(bill.getOutstandingBalance().add(penaltyAmount).setScale(2, RoundingMode.HALF_UP));
        bill.setPenaltyApplied(Boolean.TRUE);
        bill.setStatus(BillStatus.OVERDUE);
        return penaltyAmount;
    }

    private void sendBillGeneratedEmailAndMarkNotification(Bill bill) {
        BigDecimal latePenaltyPercent = tariffVersionRepository
                .findTopByMeterTypeAndEffectiveFromLessThanEqualOrderByEffectiveFromDescVersionNumberDesc(
                        bill.getMeter().getMeterType(), bill.getReading().getReadingDate())
                .map(TariffVersion::getLatePenaltyPercent)
                .orElse(BigDecimal.ZERO);
        boolean emailSent = notificationService.sendBillGeneratedEmail(bill, latePenaltyPercent);
        markLatestNotificationSent(bill.getCustomer().getId(), bill.getId(), emailSent);
    }

    private void savePaymentApprovalNotification(Bill bill, Payment payment) {
        String message = paymentApprovalNotificationMessage(bill, payment);
        if (bill.getStatus() == BillStatus.PAID) {
            notificationRepository.findTopByCustomerIdAndBillIdOrderByCreatedAtDescIdDesc(
                            bill.getCustomer().getId(), bill.getId())
                    .filter(notification -> notification.getMessage() != null
                            && notification.getMessage().contains("has been successfully processed"))
                    .ifPresentOrElse(notification -> {
                        notification.setMessage(message);
                        notification.setSent(Boolean.FALSE);
                        notificationRepository.save(notification);
                    }, () -> createPaymentNotification(bill, message));
            return;
        }
        createPaymentNotification(bill, message);
    }

    private void createPaymentNotification(Bill bill, String message) {
        Notification notification = new Notification();
        notification.setCustomer(bill.getCustomer());
        notification.setBill(bill);
        notification.setChannel("EMAIL");
        notification.setCreatedAt(LocalDateTime.now());
        notification.setSent(Boolean.FALSE);
        notification.setMessage(message);
        notificationRepository.save(notification);
    }

    private String paymentApprovalNotificationMessage(Bill bill, Payment payment) {
        String base = "Dear " + bill.getCustomer().getFullNames() + ", Your payment of "
                + payment.getAmountPaid().setScale(2, RoundingMode.HALF_UP)
                + " FRW for bill " + bill.getBillReference()
                + " was approved. Payment date: " + payment.getPaymentDate()
                + ". Due date: " + bill.getDueDate() + ". ";
        if (payment.getLatePenaltyAdded().compareTo(BigDecimal.ZERO) > 0) {
            base += "Because the payment was made after the deadline, a one-time late penalty of "
                    + payment.getLatePenaltyAdded().setScale(2, RoundingMode.HALF_UP)
                    + " FRW was added before applying the payment. ";
        }
        if (bill.getStatus() == BillStatus.PAID) {
            return base + "The bill is now fully paid and the outstanding balance is 0.00 FRW.";
        }
        return base + "Remaining outstanding balance is "
                + bill.getOutstandingBalance().setScale(2, RoundingMode.HALF_UP)
                + " FRW.";
    }

    private void markLatestNotificationSent(Long customerId, Long billId, boolean sent) {
        notificationRepository.findTopByCustomerIdAndBillIdOrderByCreatedAtDescIdDesc(customerId, billId)
                .ifPresent(notification -> {
                    notification.setSent(sent);
                    notificationRepository.save(notification);
                });
    }

    private BigDecimal pendingPaymentsTotal(Long billId) {
        return paymentRepository.findByBillId(billId).stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.PENDING_APPROVAL)
                .map(Payment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal totalApprovedPaidForBill(Long billId) {
        return paymentRepository.findByBillId(billId).stream()
                .filter(payment -> payment.getStatus() == PaymentStatus.APPROVED)
                .map(Payment::getAmountPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Customer currentCustomer() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Logged-in customer profile not found"));
    }

    private void assertCustomerCanAccess(Long customerId) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean customer = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CUSTOMER".equals(authority.getAuthority()));
        if (customer && !currentCustomer().getId().equals(customerId)) {
            throw new ApiException("Customers can only access their own records");
        }
    }

    private NotificationResponse toNotificationResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getCustomer().getId(),
                notification.getCustomer().getFullNames(),
                notification.getBill() != null ? notification.getBill().getId() : null,
                notification.getBill() != null ? notification.getBill().getBillReference() : null,
                notification.getMessage(),
                notification.getChannel(),
                notification.getCreatedAt(),
                notification.getSent()
        );
    }

    private String generateTemporaryPassword() {
        return DEFAULT_CUSTOMER_PASSWORD;
    }
}
