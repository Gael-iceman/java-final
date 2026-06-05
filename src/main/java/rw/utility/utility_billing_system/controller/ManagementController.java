package rw.utility.utility_billing_system.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import rw.utility.utility_billing_system.dto.DomainDtos.CustomerRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterReadingRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.MeterRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.PaymentRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.RejectionRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.StatusUpdateRequest;
import rw.utility.utility_billing_system.dto.DomainDtos.TariffRequest;
import rw.utility.utility_billing_system.service.CoreDomainService;

@RestController
@RequestMapping("/api")
public class ManagementController {
    private final CoreDomainService coreDomainService;

    public ManagementController(CoreDomainService coreDomainService) {
        this.coreDomainService = coreDomainService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/customers")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE / OPERATOR - Customer Management"}, summary = "Create customer",
            description = "Admin endpoint for creating an already ACTIVE customer account. It creates the customer profile, creates a ROLE_CUSTOMER login user, and emails the customer their temporary credentials.")
    public ResponseEntity<?> createCustomer(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(coreDomainService.createCustomer(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE','OPERATOR')")
    @GetMapping("/customers")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE / OPERATOR - Customer Management"}, summary = "List customers",
            description = "Returns customer records for administrative and operational review.")
    public ResponseEntity<?> customers() {
        return ResponseEntity.ok(coreDomainService.getCustomers());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/customers/pending-approvals")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE / OPERATOR - Customer Management"}, summary = "List pending customer approval IDs",
            description = "Returns only IDs for self-registered inactive customers. Admin can copy one ID into the approve endpoint.")
    public ResponseEntity<?> pendingCustomerApprovals() {
        return ResponseEntity.ok(coreDomainService.getPendingCustomerApprovalIds());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/customers/{customerId}/approve")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE / OPERATOR - Customer Management"}, summary = "Approve self-registered customer",
            description = "Activates the customer profile and matching ROLE_CUSTOMER login account, then emails the customer that their account is active.")
    public ResponseEntity<?> approveCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(coreDomainService.approveCustomer(customerId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/customers/{customerId}/status")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE / OPERATOR - Customer Management"}, summary = "Activate or deactivate a customer",
            description = "Used to enforce the business rule that inactive customers cannot receive bills. The matching ROLE_CUSTOMER login account is also activated or deactivated.")
    public ResponseEntity<?> updateCustomerStatus(@PathVariable Long customerId, @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(coreDomainService.updateCustomerStatus(customerId, request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
    @PostMapping("/meters")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE / CUSTOMER - Meter Management"}, summary = "Create meter",
            description = "Assigns a unique water or electricity meter to an existing customer. Installation date must not be in the future.")
    public ResponseEntity<?> createMeter(@Valid @RequestBody MeterRequest request) {
        return ResponseEntity.ok(coreDomainService.createMeter(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @GetMapping("/meters")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE / CUSTOMER - Meter Management"}, summary = "List all meters",
            description = "Returns all utility meters to support presentations, operations, and finance review.")
    public ResponseEntity<?> meters() {
        return ResponseEntity.ok(coreDomainService.getMeters());
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE','CUSTOMER')")
    @GetMapping("/customers/{customerId}/meters")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE / CUSTOMER - Meter Management"}, summary = "List meters for one customer",
            description = "Shows the one-to-many relationship between a customer and their assigned utility meters.")
    public ResponseEntity<?> customerMeters(@PathVariable Long customerId) {
        return ResponseEntity.ok(coreDomainService.getCustomerMeters(customerId));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/meters/{meterId}/status")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE / CUSTOMER - Meter Management"}, summary = "Activate or deactivate a meter",
            description = "Supports the business rule that only active meters can receive readings.")
    public ResponseEntity<?> updateMeterStatus(@PathVariable Long meterId, @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(coreDomainService.updateMeterStatus(meterId, request));
    }

    @PreAuthorize("hasRole('OPERATOR')")
    @PostMapping("/meter-readings")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE - Meter Readings"}, summary = "Capture meter reading",
            description = "Stores one monthly reading per meter using the server date. A MySQL trigger immediately generates a pending bill and creates the customer notification.")
    public ResponseEntity<?> captureReading(@Valid @RequestBody MeterReadingRequest request) {
        return ResponseEntity.ok(coreDomainService.captureReading(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','OPERATOR','FINANCE')")
    @GetMapping("/meter-readings")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / OPERATOR / FINANCE - Meter Readings"}, summary = "List captured readings",
            description = "Displays all recorded readings. Each successful reading creates a bill automatically through the database trigger.")
    public ResponseEntity<?> readings() {
        return ResponseEntity.ok(coreDomainService.getMeterReadings());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/tariffs")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Tariff Configuration"}, summary = "Configure tariff by creating a tariff version",
            description = "Admin endpoint for tariff configuration. Bill generation uses the latest applicable tariff for the meter type and reading date. The tariff also defines paymentDueDays, which controls the bill due deadline.")
    public ResponseEntity<?> createTariff(@Valid @RequestBody TariffRequest request) {
        return ResponseEntity.ok(coreDomainService.createTariff(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @GetMapping("/tariffs")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Tariff Configuration"}, summary = "List configured tariffs",
            description = "Returns all configured tariff versions, including VAT, paymentDueDays, and the one-time late payment penalty percentage.")
    public ResponseEntity<?> tariffs() {
        return ResponseEntity.ok(coreDomainService.getTariffs());
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @GetMapping("/bills")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Billing"}, summary = "List all bills",
            description = "Returns bills generated automatically after meter readings. New bills start as PENDING_APPROVAL until Finance/Admin reviews them.")
    public ResponseEntity<?> bills() {
        return ResponseEntity.ok(coreDomainService.getBills());
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @PostMapping("/bills/{billId}/approve")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Billing"}, summary = "Approve bill",
            description = "Admin/Finance review endpoint. Approved bills become payable by the customer.")
    public ResponseEntity<?> approveBill(@PathVariable Long billId) {
        return ResponseEntity.ok(coreDomainService.approveBill(billId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @PostMapping("/bills/{billId}/disapprove")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Billing"}, summary = "Disapprove bill",
            description = "Admin/Finance review endpoint. Disapproved bills cannot be paid.")
    public ResponseEntity<?> rejectBill(@PathVariable Long billId, @Valid @RequestBody RejectionRequest request) {
        return ResponseEntity.ok(coreDomainService.rejectBill(billId, request));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/payments")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Submit my payment",
            description = "Customer endpoint for submitting partial or full payment for their own approved bill. The payment waits for Finance/Admin approval before it affects the bill balance.")
    public ResponseEntity<?> submitPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(coreDomainService.submitCustomerPayment(request));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @GetMapping("/payments")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Payments"}, summary = "List payments",
            description = "Finance/Admin endpoint for reviewing pending, approved, and rejected customer payments.")
    public ResponseEntity<?> payments() {
        return ResponseEntity.ok(coreDomainService.getPayments());
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @GetMapping("/payments/pending-approvals")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Payments"}, summary = "List pending payment approvals",
            description = "Finance/Admin endpoint that returns only customer payment submissions still waiting for approval or disapproval.")
    public ResponseEntity<?> pendingPaymentApprovals() {
        return ResponseEntity.ok(coreDomainService.getPendingPaymentApprovals());
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @PostMapping("/payments/{paymentId}/approve")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Payments"}, summary = "Approve payment",
            description = "Approves a customer payment. This is the step that applies penalties when late, updates the outstanding balance, and can mark the bill PAID.")
    public ResponseEntity<?> approvePayment(@PathVariable Long paymentId) {
        return ResponseEntity.ok(coreDomainService.approvePayment(paymentId));
    }

    @PreAuthorize("hasAnyRole('ADMIN','FINANCE')")
    @PostMapping("/payments/{paymentId}/disapprove")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"ADMIN / FINANCE - Payments"}, summary = "Disapprove payment",
            description = "Disapproves a pending customer payment without changing the bill balance.")
    public ResponseEntity<?> rejectPayment(@PathVariable Long paymentId, @Valid @RequestBody RejectionRequest request) {
        return ResponseEntity.ok(coreDomainService.rejectPayment(paymentId, request));
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','FINANCE','ADMIN')")
    @GetMapping("/customers/{customerId}/bills")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get customer bills",
            description = "Customer-facing bill history endpoint. ROLE_CUSTOMER can use it to view their bill timeline and balances.")
    public ResponseEntity<?> customerBills(@PathVariable Long customerId) {
        return ResponseEntity.ok(coreDomainService.getCustomerBills(customerId));
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','FINANCE','ADMIN')")
    @GetMapping("/customers/{customerId}/payments")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get customer payment history",
            description = "Customer-facing payment history endpoint required by the brief.")
    public ResponseEntity<?> customerPayments(@PathVariable Long customerId) {
        return ResponseEntity.ok(coreDomainService.getCustomerPayments(customerId));
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','FINANCE','ADMIN')")
    @GetMapping("/customers/{customerId}/notifications")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get customer notifications",
            description = "Shows the customer's bill-generated notification and full-payment notification records created by database triggers.")
    public ResponseEntity<?> customerNotifications(@PathVariable Long customerId) {
        return ResponseEntity.ok(coreDomainService.getCustomerNotifications(customerId));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me/bills")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get my bills",
            description = "Customer endpoint for viewing only the logged-in customer's own bills.")
    public ResponseEntity<?> myBills() {
        return ResponseEntity.ok(coreDomainService.getMyBills());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me/payments")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get my payments",
            description = "Customer endpoint for viewing their own submitted, approved, and rejected payments.")
    public ResponseEntity<?> myPayments() {
        return ResponseEntity.ok(coreDomainService.getMyPayments());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me/notifications")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(tags = {"CUSTOMER / ADMIN / FINANCE - Customer Portal"}, summary = "Get my notifications",
            description = "Customer endpoint for viewing their own bill-generated and payment-completed notifications.")
    public ResponseEntity<?> myNotifications() {
        return ResponseEntity.ok(coreDomainService.getMyNotifications());
    }
}
