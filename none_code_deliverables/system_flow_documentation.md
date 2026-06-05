# Utility Billing System - Non-Code Deliverables

## 1. Tools and Technology Stack
- Java 21
- Spring Boot 3.5.x
- Spring Data JPA + Hibernate
- Spring Security + JWT
- MySQL 8
- Swagger (springdoc OpenAPI)
- SMTP (Gmail) for electronic notifications

## 2. Architecture Flow
1. Customer registers using `/api/auth/signup`; the account starts inactive and waits for admin approval.
2. Admin can list pending customer IDs through `/api/customers/pending-approvals` and approve one through `/api/customers/{customerId}/approve`.
3. Admin can also create an active customer directly through `/api/customers`; the system creates login credentials and sends a welcome email.
4. Staff users are created by Admin through `/api/auth/users`.
5. JWT token is attached to all secured requests.
6. Role-based permissions control API access.
7. Operators capture monthly meter readings for WATER or ELECTRICITY meters. The backend uses the current server date as the reading date.
8. MySQL trigger automatically generates a pending bill from every valid reading.
9. System calculates bill using the active tariff version for the meter type.
10. Bill generation calculates due date from the selected tariff's `paymentDueDays`.
11. Bill notification is inserted and a detailed bill email is sent. WATER emails are WASAC-branded; ELECTRICITY emails are REG-branded.
12. Finance/Admin approves or disapproves the bill.
13. Customer submits partial or full payments.
14. Finance/Admin reviews pending payment submissions through `/api/payments/pending-approvals`.
15. Finance/Admin approves or disapproves payment submissions.
16. Approved payments notify the customer by API notification and email; late payments include the penalty explanation.
17. Approved full payment marks bill as PAID and notifies customer.

## 3. Database Routines Designed
- Trigger: `trg_generate_bill_from_reading` after every valid meter reading insert.
- Trigger: `trg_process_payment` after payment approval.
- Procedure + Cursor: `sp_notify_fully_paid_bills`.
- View: `vw_bill_details`.

## 4. Normalization Notes
- Core entities are in 3NF.
- Lookup enums are separated in DB-friendly text fields.
- Relationships use FK constraints.
- Unique constraints prevent duplicates on:
  - user email/phone
  - customer national id/email/phone
  - meter number
  - one reading per meter per month/year

## 5. Business Rules Mapping
- Duplicate customer registration blocked.
- Public signup customers start inactive until admin approval.
- Admin-created customers start active and receive credentials by email.
- Admin can activate/deactivate users and customers.
- Inactive customer cannot receive bill.
- Inactive meter cannot receive reading.
- Current reading > previous reading.
- One reading per meter/month/year.
- Tariff effective date must be in the future.
- WATER and ELECTRICITY tariffs are configured separately. The implemented billing formula is flat-rate; `TIER_BASED` is currently only a tariff label.
- Tariff versions define `paymentDueDays`; the selected tariff controls the bill due deadline.
- Bill is generated automatically after reading capture.
- Bills require Finance/Admin approval before payment.
- Partial and full payments supported.
- Customers submit their own payments.
- Payments require Finance/Admin approval before affecting balance.
- Finance/Admin can list pending payment approvals.
- Approved overdue payments include late-penalty details in the customer notification and email.
- Outstanding balance auto-updated after payment approval.
- Bill marked PAID when balance becomes zero.
