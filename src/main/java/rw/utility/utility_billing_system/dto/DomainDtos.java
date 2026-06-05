package rw.utility.utility_billing_system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import rw.utility.utility_billing_system.billing.BillStatus;
import rw.utility.utility_billing_system.common.Status;
import rw.utility.utility_billing_system.meter.MeterType;
import rw.utility.utility_billing_system.payment.PaymentMethod;
import rw.utility.utility_billing_system.payment.PaymentStatus;
import rw.utility.utility_billing_system.tariff.TariffType;

public class DomainDtos {
    public record CustomerRequest(
            @Schema(example = "Uwimana Chantal")
            @NotBlank @Size(min = 3, max = 120)
            @Pattern(regexp = "^[A-Za-z][A-Za-z\\s'-]{2,119}$", message = "Full names should contain letters and spaces only")
            String fullNames,

            @Schema(example = "1199780012345678")
            @NotBlank
            @Pattern(regexp = "^[0-9]{16}$", message = "National ID must be exactly 16 digits")
            String nationalId,

            @Schema(example = "customer@utility.rw")
            @NotBlank @jakarta.validation.constraints.Email @Size(max = 120)
            String email,

            @Schema(example = "+250788456789")
            @NotBlank
            @Pattern(regexp = "^(\\+250|0)?7[2389][0-9]{7}$", message = "Phone number must be a valid Rwanda phone format")
            String phoneNumber,

            @Schema(example = "Kigali, Gasabo, Kimironko")
            @NotBlank @Size(min = 5, max = 255)
            String address
    ) {}

    public record StatusUpdateRequest(
            @Schema(example = "INACTIVE", description = "Use ACTIVE or INACTIVE")
            @NotNull
            Status status
    ) {}

    public record RejectionRequest(
            @Schema(example = "Submitted amount does not match confirmed mobile money transaction.")
            @NotBlank @Size(min = 5, max = 500)
            String reason
    ) {}

    public record MeterRequest(
            @Schema(example = "MTR-WTR-0001")
            @NotBlank
            @Pattern(regexp = "^[A-Z0-9-]{5,50}$", message = "Meter number must be 5-50 uppercase letters, numbers or dashes")
            String meterNumber,

            @Schema(example = "WATER")
            @NotNull
            MeterType meterType,

            @Schema(example = "2026-02-10", description = "Installation date must not be in the future.")
            @NotNull @PastOrPresent
            LocalDate installationDate,

            @Schema(example = "1")
            @NotNull @Positive
            Long customerId
    ) {}

    public record MeterReadingRequest(
            @Schema(example = "1")
            @NotNull @Positive
            Long meterId,

            @Schema(example = "120.50")
            @NotNull @DecimalMin(value = "0.00", inclusive = true)
            BigDecimal previousReading,

            @Schema(example = "140.25")
            @NotNull @DecimalMin(value = "0.01", inclusive = true)
            BigDecimal currentReading
    ) {}

    public record TariffRequest(
            @Schema(example = "WATER", description = "For the standard demo flow, use WATER to match the sample customer meter.")
            @NotNull
            MeterType meterType,

            @Schema(example = "FLAT")
            @NotNull
            TariffType tariffType,

            @Schema(example = "75.00")
            @NotNull @DecimalMin("0.00")
            BigDecimal unitPrice,

            @Schema(example = "1000.00")
            @NotNull @DecimalMin("0.00")
            BigDecimal fixedServiceCharge,

            @Schema(example = "18.00")
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
            BigDecimal vatPercent,

            @Schema(example = "5.00")
            @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
            BigDecimal latePenaltyPercent,

            @Schema(example = "15", description = "Number of days after bill generation before payment is due.")
            @NotNull @Min(1) @Max(90)
            Integer paymentDueDays,

            @Schema(example = "2026-05-28", description = "Use today or a future date. For same-day demo testing, today is recommended.")
            @NotNull @FutureOrPresent
            LocalDate effectiveFrom,

            @Schema(example = "1")
            @NotNull @Positive
            Integer versionNumber
    ) {}

    public record PaymentRequest(
            @Schema(example = "BILL-1A2B3C4D")
            @NotBlank
            @Pattern(regexp = "^BILL-[A-Z0-9]{8}$", message = "Bill reference must follow BILL-XXXXXXXX format")
            String billReference,

            @Schema(example = "5000.00")
            @NotNull @DecimalMin("0.01")
            BigDecimal amountPaid,

            @Schema(example = "MOBILE_MONEY")
            @NotNull
            PaymentMethod paymentMethod,

            @Schema(example = "2026-05-28T10:30:00", description = "Exact payment timestamp. Used to determine whether payment is late.")
            @NotNull @PastOrPresent
            LocalDateTime paymentDate
    ) {}

    @Schema(name = "CustomerResponse", description = "Registered customer profile")
    public record CustomerResponse(
            Long id,
            String fullNames,
            String nationalId,
            String email,
            String phoneNumber,
            String address,
            Status status,
            @Schema(description = "Temporary password returned only when admin creates a customer account")
            String temporaryPassword
    ) {}

    @Schema(name = "MeterResponse", description = "Utility meter assigned to a customer")
    public record MeterResponse(
            Long id,
            String meterNumber,
            MeterType meterType,
            LocalDate installationDate,
            Status status,
            Long customerId,
            String customerName
    ) {}

    @Schema(name = "MeterReadingResponse", description = "Monthly meter reading captured by an operator")
    public record MeterReadingResponse(
            Long id,
            Long meterId,
            String meterNumber,
            BigDecimal previousReading,
            BigDecimal currentReading,
            BigDecimal unitsConsumed,
            LocalDate readingDate,
            Integer readingMonth,
            Integer readingYear
    ) {}

    @Schema(name = "TariffResponse", description = "Tariff version used for billing calculations")
    public record TariffResponse(
            Long id,
            MeterType meterType,
            TariffType tariffType,
            BigDecimal unitPrice,
            BigDecimal fixedServiceCharge,
            BigDecimal vatPercent,
            BigDecimal latePenaltyPercent,
            Integer paymentDueDays,
            LocalDate effectiveFrom,
            Integer versionNumber
    ) {}

    @Schema(name = "BillResponse", description = "Calculated bill for a specific customer, meter, and month")
    public record BillResponse(
            Long id,
            String billReference,
            Long customerId,
            String customerName,
            Long meterId,
            String meterNumber,
            Long readingId,
            Integer billingMonth,
            Integer billingYear,
            BigDecimal amountBeforeTax,
            BigDecimal taxAmount,
            BigDecimal totalAmount,
            BigDecimal penaltyAmount,
            BigDecimal outstandingBalance,
            Boolean penaltyApplied,
            BillStatus status,
            LocalDateTime generatedAt,
            LocalDateTime dueDate
    ) {}

    @Schema(name = "PaymentResponse", description = "Recorded payment against a bill")
    public record PaymentResponse(
            Long id,
            Long billId,
            String billReference,
            BigDecimal amountPaid,
            PaymentMethod paymentMethod,
            LocalDateTime paymentDate,
            BigDecimal previousOutstandingBalance,
            BigDecimal remainingOutstandingBalance,
            BigDecimal totalPaidSoFar,
            BigDecimal latePenaltyAdded,
            BillStatus billStatusAfterPayment,
            PaymentStatus paymentStatus,
            LocalDateTime reviewedAt,
            String rejectionReason,
            String paymentOutcome,
            String message
    ) {}

    @Schema(name = "NotificationResponse", description = "Notification stored by trigger or procedure for a customer")
    public record NotificationResponse(
            Long id,
            Long customerId,
            String customerName,
            Long billId,
            String billReference,
            String message,
            String channel,
            LocalDateTime createdAt,
            Boolean sent
    ) {}
}
