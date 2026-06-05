package rw.utility.utility_billing_system.service;

import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.InternetAddress;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import rw.utility.utility_billing_system.meter.MeterType;
import rw.utility.utility_billing_system.model.Bill;
import rw.utility.utility_billing_system.model.Payment;

@Service
public class NotificationService {
    private final JavaMailSender mailSender;
    private final String fromEmail;

    public NotificationService(JavaMailSender mailSender,
                               @Value("${spring.mail.username}") String fromEmail) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public boolean sendBillGeneratedEmail(Bill bill, BigDecimal latePenaltyPercent) {
        String subject = brandName(bill) + " Bill " + bill.getBillReference();
        String html = buildBillGeneratedHtmlMessage(bill, latePenaltyPercent);
        return sendHtmlEmail(bill.getCustomer().getEmail(), subject, html, brandName(bill));
    }

    public boolean sendPaymentApprovedEmail(Bill bill, Payment payment) {
        String subject = brandName(bill) + " Payment Approved - " + bill.getBillReference();
        String html = buildPaymentApprovedHtmlMessage(bill, payment);
        return sendHtmlEmail(bill.getCustomer().getEmail(), subject, html, brandName(bill));
    }

    public boolean sendAdminCreatedCustomerWelcomeEmail(String to, String customerName, String email, String temporaryPassword) {
        String subject = "Welcome to WASAC and REG Digital Utility Services";
        String html = buildAdminCreatedCustomerWelcomeHtml(customerName, email, temporaryPassword);
        return sendHtmlEmail(to, subject, html, "WASAC / REG Utility");
    }

    public boolean sendCustomerActivatedEmail(String to, String customerName) {
        String subject = "Your WASAC and REG customer account is active";
        String html = buildCustomerActivatedHtml(customerName);
        return sendHtmlEmail(to, subject, html, "WASAC / REG Utility");
    }

    private boolean sendHtmlEmail(String to, String subject, String html) {
        return sendHtmlEmail(to, subject, html, "WASAC/REG Utility");
    }

    private boolean sendHtmlEmail(String to, String subject, String html, String senderName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(new InternetAddress(fromEmail, senderName));
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
            return true;
        } catch (MailException | jakarta.mail.MessagingException | UnsupportedEncodingException e) {
            return false;
        }
    }

    private String buildBillGeneratedHtmlMessage(Bill bill, BigDecimal latePenaltyPercent) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String customerName = bill.getCustomer().getFullNames();
        String monthYear = bill.getBillingMonth() + "/" + bill.getBillingYear();
        BigDecimal units = bill.getReading().getCurrentReading().subtract(bill.getReading().getPreviousReading()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal estimatedPenalty = bill.getOutstandingBalance()
                .multiply(latePenaltyPercent)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        String brandName = brandName(bill);
        String utilityLabel = utilityLabel(bill);
        String accentColor = accentColor(bill);
        String softBackground = softBackground(bill);
        return """
                <div style="font-family:Arial,sans-serif;background:%s;padding:28px;color:#172033;">
                  <div style="max-width:720px;margin:auto;background:#ffffff;border-radius:18px;overflow:hidden;border:1px solid #d7e5f7;box-shadow:0 18px 45px rgba(20,46,90,.12);">
                    <div style="background:%s;padding:26px 30px;color:#ffffff;">
                      <p style="margin:0 0 6px 0;font-size:13px;letter-spacing:.08em;text-transform:uppercase;">%s</p>
                      <h1 style="margin:0;font-size:26px;line-height:1.25;">Your %s bill is ready</h1>
                      <p style="margin:10px 0 0 0;font-size:15px;opacity:.95;">Bill reference %s for %s</p>
                    </div>
                    <div style="padding:28px 30px;">
                      <p>Dear <strong>%s</strong>,</p>
                      <p>Your monthly utility bill was generated automatically after the operator captured your meter reading. Please settle it before the deadline to avoid a late payment penalty.</p>
                      <div style="margin:22px 0;padding:20px;border-radius:14px;background:#f8fbff;border:1px solid #d9e8fb;">
                        <table style="width:100%%;border-collapse:collapse;font-size:14px;">
                          <tr><td style="padding:8px 0;color:#5b677a;">Meter</td><td style="padding:8px 0;text-align:right;font-weight:700;">%s (%s)</td></tr>
                          <tr><td style="padding:8px 0;color:#5b677a;">Previous reading</td><td style="padding:8px 0;text-align:right;">%s</td></tr>
                          <tr><td style="padding:8px 0;color:#5b677a;">Current reading</td><td style="padding:8px 0;text-align:right;">%s</td></tr>
                          <tr><td style="padding:8px 0;color:#5b677a;">Units consumed</td><td style="padding:8px 0;text-align:right;">%s</td></tr>
                          <tr><td style="padding:8px 0;color:#5b677a;">Generated at</td><td style="padding:8px 0;text-align:right;">%s</td></tr>
                          <tr><td style="padding:8px 0;color:#5b677a;">Payment deadline</td><td style="padding:8px 0;text-align:right;font-weight:700;color:#b42318;">%s</td></tr>
                        </table>
                      </div>
                      <div style="margin:22px 0;padding:20px;border-radius:14px;background:#ffffff;border:1px solid #e3e8ef;">
                        <table style="width:100%%;border-collapse:collapse;font-size:15px;">
                          <tr><td style="padding:9px 0;color:#5b677a;">Consumption + service charge</td><td style="padding:9px 0;text-align:right;">%s FRW</td></tr>
                          <tr><td style="padding:9px 0;color:#5b677a;">Tax</td><td style="padding:9px 0;text-align:right;">%s FRW</td></tr>
                          <tr><td style="padding:12px 0;border-top:1px solid #e5e7eb;font-weight:800;font-size:18px;">Total to pay</td><td style="padding:12px 0;border-top:1px solid #e5e7eb;text-align:right;font-weight:800;font-size:18px;color:%s;">%s FRW</td></tr>
                          <tr><td style="padding:9px 0;color:#5b677a;">Outstanding balance</td><td style="padding:9px 0;text-align:right;font-weight:700;">%s FRW</td></tr>
                        </table>
                      </div>
                      <div style="margin:22px 0;padding:16px;background:#fff7ed;border:1px solid #fed7aa;border-radius:12px;color:#9a3412;">
                        <strong>Late payment rule:</strong> if payment is made after %s, a one-time <strong>%s%%</strong> penalty of about <strong>%s FRW</strong> will be added to the outstanding balance.
                      </div>
                      <p style="margin-bottom:0;">Thank you for using %s digital utility services.</p>
                    </div>
                    <div style="padding:16px 30px;background:#f8fafc;border-top:1px solid #e5e7eb;color:#64748b;font-size:12px;">
                      Email generated at: %s
                    </div>
                  </div>
                </div>
                """.formatted(
                softBackground,
                accentColor,
                brandName,
                utilityLabel,
                bill.getBillReference(),
                monthYear,
                customerName,
                bill.getMeter().getMeterNumber(),
                bill.getMeter().getMeterType(),
                bill.getReading().getPreviousReading(),
                bill.getReading().getCurrentReading(),
                units,
                formatDateTime(bill.getGeneratedAt()),
                formatDateTime(bill.getDueDate()),
                money(bill.getAmountBeforeTax()),
                money(bill.getTaxAmount()),
                accentColor,
                money(bill.getTotalAmount()),
                money(bill.getOutstandingBalance()),
                formatDateTime(bill.getDueDate()),
                money(latePenaltyPercent),
                money(estimatedPenalty),
                brandName,
                now);
    }

    private String buildPaymentApprovedHtmlMessage(Bill bill, Payment payment) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        String customerName = bill.getCustomer().getFullNames();
        String monthYear = bill.getBillingMonth() + "/" + bill.getBillingYear();
        String brandName = brandName(bill);
        String utilityLabel = utilityLabel(bill);
        boolean penaltyApplied = payment.getLatePenaltyAdded().compareTo(BigDecimal.ZERO) > 0;
        String statusText = bill.getOutstandingBalance().compareTo(BigDecimal.ZERO) == 0
                ? "PAID IN FULL. Outstanding balance is now 0.00 FRW."
                : "PAYMENT APPROVED. Remaining outstanding balance is "
                + money(bill.getOutstandingBalance()) + " FRW.";
        String penaltyBlock = penaltyApplied
                ? """
                      <div style="margin:18px 0;padding:16px;background:#fff7ed;border:1px solid #fed7aa;border-radius:10px;color:#9a3412;">
                        <strong>Late payment penalty applied:</strong>
                        <p style="margin:8px 0 0 0;">The payment timestamp is after the bill deadline, so the system added a one-time penalty of <strong>%s FRW</strong> before deducting this payment.</p>
                        <p style="margin:8px 0 0 0;">Previous balance: <strong>%s FRW</strong>. Balance after penalty and payment: <strong>%s FRW</strong>.</p>
                      </div>
                  """.formatted(
                        money(payment.getLatePenaltyAdded()),
                        money(payment.getPreviousOutstandingBalance()),
                        money(payment.getRemainingOutstandingBalance()))
                : """
                      <div style="margin:18px 0;padding:14px;background:#ecfdf5;border:1px solid #86efac;border-radius:10px;color:#166534;">
                        No late penalty was added to this approved payment.
                      </div>
                  """;
        return """
                <div style="font-family:Arial,sans-serif;background:#f4f8ff;padding:24px;">
                  <div style="max-width:650px;margin:auto;background:#ffffff;border-radius:12px;overflow:hidden;border:1px solid #dde7ff;">
                    <div style="background:%s;padding:18px 24px;color:#ffffff;">
                      <h2 style="margin:0;">%s</h2>
                      <p style="margin:6px 0 0 0;opacity:.95;">Payment Approval Confirmation</p>
                    </div>
                    <div style="padding:24px;">
                      <p>Dear <strong>%s</strong>,</p>
                      <p>Your payment for the <strong>%s</strong> %s bill has been approved.</p>
                      <div style="margin:18px 0;padding:16px;background:#f8fbff;border:1px solid #d9e8fb;border-radius:10px;">
                        <p style="margin:6px 0;"><strong>Bill reference:</strong> %s</p>
                        <p style="margin:6px 0;"><strong>Payment amount:</strong> %s FRW</p>
                        <p style="margin:6px 0;"><strong>Payment date:</strong> %s</p>
                        <p style="margin:6px 0;"><strong>Bill deadline:</strong> %s</p>
                      </div>
                      %s
                      <div style="margin:18px 0;padding:14px;background:#eff6ff;border:1px solid #93c5fd;border-radius:8px;">
                        <p style="margin:0;color:#1d4ed8;">Status: %s</p>
                      </div>
                      <p style="margin-bottom:0;">Thank you for using %s digital utility services.</p>
                    </div>
                    <div style="padding:14px 24px;background:#f9fafb;border-top:1px solid #e5e7eb;color:#4b5563;font-size:12px;">
                      Generated at: %s
                    </div>
                  </div>
                </div>
                """.formatted(
                accentColor(bill),
                brandName,
                customerName,
                monthYear,
                utilityLabel,
                bill.getBillReference(),
                money(payment.getAmountPaid()),
                formatDateTime(payment.getPaymentDate()),
                formatDateTime(bill.getDueDate()),
                penaltyBlock,
                statusText,
                brandName,
                now);
    }

    private String buildAdminCreatedCustomerWelcomeHtml(String customerName, String email, String temporaryPassword) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return """
                <div style="font-family:Arial,sans-serif;background:#eef7ff;padding:28px;color:#172033;">
                  <div style="max-width:680px;margin:auto;background:#ffffff;border-radius:18px;overflow:hidden;border:1px solid #d7e5f7;box-shadow:0 18px 45px rgba(20,46,90,.12);">
                    <div style="background:linear-gradient(135deg,#0b5cab,#047857);padding:26px 30px;color:#ffffff;">
                      <p style="margin:0 0 6px 0;font-size:13px;letter-spacing:.08em;text-transform:uppercase;">WASAC / Rwanda Energy Group</p>
                      <h1 style="margin:0;font-size:26px;line-height:1.25;">Your customer account is ready</h1>
                    </div>
                    <div style="padding:28px 30px;">
                      <p>Dear <strong>%s</strong>,</p>
                      <p>An administrator has created and activated your integrated utility customer account for water and electricity services.</p>
                      <div style="margin:22px 0;padding:18px;border-radius:14px;background:#f8fbff;border:1px solid #d9e8fb;">
                        <p style="margin:0 0 10px 0;color:#5b677a;">Use these credentials to sign in:</p>
                        <p style="margin:6px 0;"><strong>Email:</strong> %s</p>
                        <p style="margin:6px 0;"><strong>Temporary password:</strong> %s</p>
                      </div>
                      <p>Please change this temporary password after your first successful login.</p>
                      <p style="margin-bottom:0;">You can view bills, notifications, and submit customer payments from your customer portal endpoints.</p>
                    </div>
                    <div style="padding:16px 30px;background:#f8fafc;border-top:1px solid #e5e7eb;color:#64748b;font-size:12px;">
                      Email generated at: %s
                    </div>
                  </div>
                </div>
                """.formatted(customerName, email, temporaryPassword, now);
    }

    private String buildCustomerActivatedHtml(String customerName) {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        return """
                <div style="font-family:Arial,sans-serif;background:#f0fdf4;padding:28px;color:#172033;">
                  <div style="max-width:650px;margin:auto;background:#ffffff;border-radius:16px;overflow:hidden;border:1px solid #bbf7d0;">
                    <div style="background:#047857;padding:24px 28px;color:#ffffff;">
                      <h1 style="margin:0;font-size:24px;">Your account has been activated</h1>
                      <p style="margin:8px 0 0 0;opacity:.95;">WASAC and Rwanda Energy Group customer portal</p>
                    </div>
                    <div style="padding:26px 28px;">
                      <p>Dear <strong>%s</strong>,</p>
                      <p>Your customer registration has been approved by an administrator. You can now log in using the email and password you submitted during signup.</p>
                      <div style="margin:18px 0;padding:14px;background:#ecfdf5;border:1px solid #86efac;border-radius:10px;color:#166534;">
                        <strong>Status:</strong> ACTIVE
                      </div>
                      <p style="margin-bottom:0;">After login, you can view your bills, notifications, and make payments from the customer endpoints.</p>
                    </div>
                    <div style="padding:14px 28px;background:#f9fafb;border-top:1px solid #e5e7eb;color:#4b5563;font-size:12px;">
                      Generated at: %s
                    </div>
                  </div>
                </div>
                """.formatted(customerName, now);
    }

    private String brandName(Bill bill) {
        return bill.getMeter().getMeterType() == MeterType.ELECTRICITY
                ? "Rwanda Energy Group (REG)"
                : "Water and Sanitation Corporation (WASAC)";
    }

    private String utilityLabel(Bill bill) {
        return bill.getMeter().getMeterType() == MeterType.ELECTRICITY ? "electricity" : "water";
    }

    private String accentColor(Bill bill) {
        return bill.getMeter().getMeterType() == MeterType.ELECTRICITY ? "#f97316" : "#0b5cab";
    }

    private String softBackground(Bill bill) {
        return bill.getMeter().getMeterType() == MeterType.ELECTRICITY ? "#fff7ed" : "#edf5ff";
    }

    private String formatDateTime(LocalDateTime value) {
        return value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    private String money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

}
