# Utility Billing System ERD, Flow Diagrams, And Manager Pitch

This document contains Mermaid diagrams for the database ERD and the Spring Boot backend flow.
You can preview these diagrams in GitHub, VS Code with a Mermaid extension, or by pasting each block into https://mermaid.live.

## 1. Database ERD

```mermaid
erDiagram
    ROLES ||--o{ USERS : "assigns access role"
    USERS ||--o| CUSTOMERS : "logical customer login by email"
    CUSTOMERS ||--o{ METERS : "owns"
    METERS ||--o{ METER_READINGS : "has readings"
    METER_READINGS ||--o| BILLS : "generates bill"
    CUSTOMERS ||--o{ BILLS : "receives"
    METERS ||--o{ BILLS : "billed from"
    BILLS ||--o{ PAYMENTS : "receives"
    CUSTOMERS ||--o{ NOTIFICATIONS : "receives"
    BILLS ||--o{ NOTIFICATIONS : "may reference"
    TARIFF_VERSIONS ||--o{ BILLS : "logical pricing match"

    ROLES {
        bigint id PK
        boolean deleted
        enum name UK "ROLE_ADMIN, ROLE_OPERATOR, ROLE_FINANCE, ROLE_CUSTOMER"
    }

    USERS {
        bigint id PK
        boolean deleted
        string full_names
        string email UK
        string phone_number UK
        string password "BCrypt hash"
        enum status "ACTIVE, INACTIVE"
        bigint role_id FK
    }

    CUSTOMERS {
        bigint id PK
        boolean deleted
        string full_names
        string national_id UK "16 digits"
        string email UK
        string phone_number UK
        string address
        enum status "ACTIVE, INACTIVE"
    }

    METERS {
        bigint id PK
        boolean deleted
        string meter_number UK
        enum meter_type "WATER, ELECTRICITY"
        date installation_date
        enum status "ACTIVE, INACTIVE"
        bigint customer_id FK
    }

    METER_READINGS {
        bigint id PK
        boolean deleted
        decimal previous_reading
        decimal current_reading
        date reading_date
        int reading_month
        int reading_year
        bigint meter_id FK
    }

    TARIFF_VERSIONS {
        bigint id PK
        boolean deleted
        enum meter_type "WATER, ELECTRICITY"
        enum tariff_type "FLAT, TIER_BASED"
        decimal unit_price
        decimal fixed_service_charge
        decimal vat_percent
        decimal late_penalty_percent
        int payment_due_days
        date effective_from
        int version_number
    }

    BILLS {
        bigint id PK
        boolean deleted
        string bill_reference UK
        bigint customer_id FK
        bigint meter_id FK
        bigint reading_id FK
        int billing_month
        int billing_year
        decimal amount_before_tax
        decimal tax_amount
        decimal total_amount
        decimal penalty_amount
        decimal outstanding_balance
        boolean penalty_applied
        enum status "PENDING_APPROVAL, APPROVED, REJECTED, PARTIALLY_PAID, PAID, OVERDUE"
        datetime generated_at
        datetime due_date
    }

    PAYMENTS {
        bigint id PK
        boolean deleted
        bigint bill_id FK
        decimal amount_paid
        enum payment_method "CASH, MOBILE_MONEY, BANK_TRANSFER, CARD"
        datetime payment_date
        enum status "PENDING_APPROVAL, APPROVED, REJECTED"
        decimal previous_outstanding_balance
        decimal remaining_outstanding_balance
        decimal total_paid_so_far
        decimal late_penalty_added
        enum bill_status_after_payment
        string payment_outcome
        string message
        string rejection_reason
        datetime reviewed_at
    }

    NOTIFICATIONS {
        bigint id PK
        boolean deleted
        bigint customer_id FK
        bigint bill_id FK "nullable"
        string message
        string channel
        datetime created_at
        boolean sent
    }
```

### ERD Explanation

- `roles` and `users` control authentication and authorization.
- `customers` stores the utility customer profile: national ID, address, customer status, email, and phone.
- Customer login is represented by a matching `users.email` and `customers.email`. This is a logical relationship, not a physical foreign key.
- `meters` belong to customers. A customer can have multiple water or electricity meters.
- `meter_readings` record monthly consumption. The pair `meter_id + reading_month + reading_year` is unique.
- `bills` are generated from meter readings. Each bill links back to the customer, meter, and reading.
- `tariff_versions` are pricing rules. They are selected by `meter_type` and `effective_from`, not by a direct bill foreign key.
- `payments` belong to bills and wait for Finance/Admin approval before they reduce the outstanding balance.
- `notifications` belong to customers and can optionally reference a bill.

## 2. Spring Boot Request Flow

```mermaid
flowchart TD
    Client["Client: Swagger, Postman, or Frontend"] --> Security["Spring Security Filter Chain"]
    Security --> PublicCheck{"Public endpoint?"}
    PublicCheck -- "Yes" --> AuthController["AuthController: signup or login"]
    PublicCheck -- "No" --> JwtFilter["JwtAuthFilter validates Bearer JWT"]
    JwtFilter --> UserDetails["CustomUserDetailsService loads user and role"]
    UserDetails --> RoleCheck{"@PreAuthorize role allowed?"}
    RoleCheck -- "No" --> Forbidden["403 Forbidden"]
    RoleCheck -- "Yes" --> Controller["REST Controller"]
    AuthController --> Service["Service Layer"]
    Controller --> Service
    Service --> Repository["Spring Data JPA Repository"]
    Repository --> MySQL["MySQL Database"]
    MySQL --> Routines["Triggers, procedures, and view"]
    Routines --> MySQL
    MySQL --> Repository
    Repository --> Service
    Service --> Response["DTO Response"]
    Response --> Client
```

### Spring Boot Flow Explanation

Every protected API call first goes through Spring Security. The JWT filter reads the `Authorization: Bearer <token>` header, extracts the email, reloads the user from MySQL, and attaches authorities like `ROLE_ADMIN` or `ROLE_CUSTOMER`. Then `@PreAuthorize` decides whether the endpoint is allowed.

## 3. Main Business Functionality Flow

```mermaid
flowchart TD
    Start["Start"] --> SignupOrLogin["Customer signs up or user logs in"]

    SignupOrLogin --> SignupDecision{"Self-registered customer?"}
    SignupDecision -- "Yes" --> InactiveCustomer["Create INACTIVE ROLE_CUSTOMER user and INACTIVE customer profile"]
    InactiveCustomer --> PendingCustomers["Admin calls GET /api/customers/pending-approvals"]
    PendingCustomers --> ApproveCustomer["Admin calls POST /api/customers/{customerId}/approve"]
    ApproveCustomer --> ActiveCustomer["Customer user and profile become ACTIVE"]

    SignupDecision -- "No" --> Authenticated["Authenticated staff/customer request"]
    ActiveCustomer --> Authenticated

    Authenticated --> SetupCustomer["Admin creates customer: POST /api/customers"]
    SetupCustomer --> SetupMeter["Admin or Operator creates meter: POST /api/meters"]
    SetupMeter --> SetupTariff["Admin creates tariff: POST /api/tariffs"]
    SetupTariff --> CaptureReading["Operator captures reading: POST /api/meter-readings"]
    CaptureReading --> TriggerBill["MySQL trigger calculates bill"]
    TriggerBill --> PendingBill["Bill created as PENDING_APPROVAL"]
    PendingBill --> ReviewBill["Finance/Admin reviews GET /api/bills"]
    ReviewBill --> BillDecision{"Bill valid?"}
    BillDecision -- "No" --> RejectedBill["POST /api/bills/{billId}/disapprove"]
    BillDecision -- "Yes" --> ApprovedBill["POST /api/bills/{billId}/approve"]
    ApprovedBill --> CustomerViewsBill["Customer views GET /api/me/bills"]
    CustomerViewsBill --> SubmitPayment["Customer pays: POST /api/payments"]
    SubmitPayment --> PendingPayment["Payment created as PENDING_APPROVAL"]
    PendingPayment --> ReviewPayment["Finance/Admin reviews GET /api/payments/pending-approvals"]
    ReviewPayment --> PaymentDecision{"Payment valid?"}
    PaymentDecision -- "No" --> RejectedPayment["POST /api/payments/{paymentId}/disapprove"]
    PaymentDecision -- "Yes" --> ApprovedPayment["POST /api/payments/{paymentId}/approve"]
    ApprovedPayment --> BalanceUpdate["System updates bill balance"]
    BalanceUpdate --> PaidDecision{"Outstanding balance zero?"}
    PaidDecision -- "No" --> PartialOrOverdue["Bill becomes PARTIALLY_PAID or OVERDUE"]
    PaidDecision -- "Yes" --> PaidBill["Bill becomes PAID"]
    PartialOrOverdue --> Notify["Notification stored and email attempted"]
    PaidBill --> Notify
    RejectedBill --> End["End"]
    RejectedPayment --> End
    Notify --> End
```

## 4. Bill Calculation Flow

```mermaid
flowchart LR
    Reading["Operator submits previousReading and currentReading"] --> Units["unitsConsumed = currentReading - previousReading"]
    Units --> Tariff["Find latest tariff for meterType and readingDate"]
    Tariff --> BeforeTax["amountBeforeTax = unitsConsumed * unitPrice + fixedServiceCharge"]
    BeforeTax --> Tax["taxAmount = amountBeforeTax * vatPercent / 100"]
    Tax --> Total["totalAmount = amountBeforeTax + taxAmount"]
    Total --> Balance["outstandingBalance = totalAmount"]
    Balance --> Pending["status = PENDING_APPROVAL"]
```

### Calculation Example

If the operator records:

```text
previousReading = 120.50
currentReading = 190.25
unitsConsumed = 69.75
```

And the tariff is:

```text
unitPrice = 82
fixedServiceCharge = 1100
vatPercent = 18
```

Then:

```text
amountBeforeTax = (69.75 * 82) + 1100 = 6819.50
taxAmount = 6819.50 * 18 / 100 = 1227.51
totalAmount = 6819.50 + 1227.51 = 8047.01
outstandingBalance = 8047.01
```

## 5. Sequence Diagram

```mermaid
sequenceDiagram
    actor Customer
    actor Admin
    actor Operator
    actor Finance
    participant API as Spring Boot API
    participant Security as Spring Security JWT
    participant DB as MySQL Database
    participant Trigger as Billing Trigger

    Customer->>API: POST /api/auth/signup
    API->>DB: Create inactive user and customer profile
    Admin->>API: GET /api/customers/pending-approvals
    Admin->>API: POST /api/customers/{id}/approve
    API->>DB: Activate customer profile and login user

    Admin->>API: POST /api/customers
    API->>DB: Create active customer and ROLE_CUSTOMER login
    Admin->>API: POST /api/meters
    API->>DB: Assign meter to customer
    Admin->>API: POST /api/tariffs
    API->>DB: Save tariff version

    Operator->>API: POST /api/meter-readings
    API->>Security: Validate ROLE_OPERATOR
    API->>DB: Save meter reading
    DB->>Trigger: AFTER INSERT on meter_readings
    Trigger->>DB: Calculate and insert PENDING_APPROVAL bill

    Finance->>API: GET /api/bills
    Finance->>API: POST /api/bills/{id}/approve
    API->>DB: Mark bill APPROVED

    Customer->>API: GET /api/me/bills
    Customer->>API: POST /api/payments
    API->>DB: Save PENDING_APPROVAL payment

    Finance->>API: GET /api/payments/pending-approvals
    Finance->>API: POST /api/payments/{id}/approve
    API->>DB: Apply payment and update bill status
    API->>DB: Store payment notification
```

## 6. Role-Based Functional Map

```mermaid
flowchart LR
    Admin["ROLE_ADMIN"] --> A1["Manage users"]
    Admin --> A2["Create customers"]
    Admin --> A3["Approve self-registered customers"]
    Admin --> A4["Create meters"]
    Admin --> A5["Configure tariffs"]
    Admin --> A6["Approve or reject bills"]
    Admin --> A7["Approve or reject payments"]

    Operator["ROLE_OPERATOR"] --> O1["View customers and meters"]
    Operator --> O2["Create meters"]
    Operator --> O3["Capture meter readings"]
    Operator --> O4["View meter readings"]

    Finance["ROLE_FINANCE"] --> F1["View customers, meters, readings, tariffs"]
    Finance --> F2["Approve or reject bills"]
    Finance --> F3["Review and approve payments"]
    Finance --> F4["View customer billing history"]

    Customer["ROLE_CUSTOMER"] --> C1["View own bills"]
    Customer --> C2["Submit payments"]
    Customer --> C3["View own payments"]
    Customer --> C4["View own notifications"]
```

## 7. Manager Pitch

### 30-Second Pitch

This backend digitizes the full utility billing cycle: customer onboarding, meter assignment, meter reading, automatic bill calculation, bill approval, customer payment, finance approval, and notifications. The main value is control and traceability. Every bill traces back to a customer, meter, reading, and tariff. Every payment is reviewed before it changes the customer balance.

### 2-Minute Pitch Script

Start with the business problem:

"Utility billing becomes risky when customer records, readings, bills, and payments are handled manually or in disconnected systems. This solution brings the process into one controlled backend."

Explain the actors:

"The system has four roles. Admin manages users, customers, meters, and tariffs. Operators capture meter readings. Finance approves bills and payments. Customers view their own bills, make payments, and receive notifications."

Explain the process:

"A customer can register, but they cannot use the system until an admin approves them. Once a customer is active and has a meter, an operator records the meter reading. The database automatically calculates a bill using the correct tariff. The bill starts in pending approval so Finance or Admin can verify it before it becomes payable."

Explain the controls:

"Payments do not immediately reduce the outstanding balance. They also enter a pending state. Finance or Admin must approve the payment first. This protects the organization from incorrect or fraudulent payment claims."

Close with business value:

"The system improves accountability, reduces manual calculation errors, separates duties between departments, and gives management a clear view of customers, bills, payment status, and outstanding balances."

### How To Present The ERD

Use this order:

1. Start with `customers`.
2. Show that each customer can have many `meters`.
3. Show that each meter produces monthly `meter_readings`.
4. Show that each reading produces a `bill`.
5. Show that each bill can receive many `payments`.
6. Show that `tariff_versions` control bill calculation.
7. Show that `users` and `roles` secure access.

Manager-friendly explanation:

"The ERD shows that billing is auditable. A bill is not just typed manually; it traces back to a customer, a meter, a reading, and a tariff. That gives management confidence in revenue records."

### How To Present The Spring Boot Flow

Use this explanation:

"Every request first passes through Spring Security. Public endpoints like signup and login are open. Everything else requires a JWT token. After login, the system checks the user's role before allowing access to the controller. The controller calls the service layer, the service applies business rules, and repositories communicate with MySQL."

### Key Manager Benefits

- Better revenue control through approved bills and approved payments.
- Better fraud prevention because customers cannot directly mark bills as paid.
- Better operational accountability because operators capture readings while Finance/Admin approve money-related actions.
- Better customer service because customers can view their own bills, payments, and notifications.
- Better auditability because bills connect back to meter readings and tariffs.

### Questions Managers May Ask

**How do we know the bill is correct?**

The bill is calculated from meter readings and tariff rules:

```text
unitsConsumed = currentReading - previousReading
totalAmount = ((unitsConsumed * unitPrice) + fixedServiceCharge) + VAT
```

**Why does a bill start as pending?**

Because the system separates automatic calculation from business approval. The database generates the bill, but Finance/Admin must approve it before the customer can pay.

**Why does a payment start as pending?**

Because a submitted payment needs verification. Only after Finance/Admin approves it does the outstanding balance change.

**Why are roles important?**

Roles reduce operational risk. Operators cannot approve payments, customers cannot view other customers' bills, and finance actions are protected.

### Suggested Demo Path

1. Login as Admin.
2. Show users and roles.
3. Create or approve a customer.
4. Create a meter for that customer.
5. Login as Operator and capture a meter reading.
6. Login as Finance and show the new pending bill.
7. Approve the bill.
8. Login as Customer and submit a payment.
9. Login as Finance and approve the payment.
10. Show updated bill balance and customer notifications.

## 8. What The Finance Role Does

`ROLE_FINANCE` is the financial review and approval role. Finance is not responsible for creating users, creating staff, approving customer registration, or configuring the whole system. Finance focuses on money-related review.

Finance can:

- View customers: `GET /api/customers`
- View meters: `GET /api/meters`
- View meter readings: `GET /api/meter-readings`
- View tariffs: `GET /api/tariffs`
- View all bills: `GET /api/bills`
- Approve bills: `POST /api/bills/{billId}/approve`
- Disapprove bills: `POST /api/bills/{billId}/disapprove`
- View payments: `GET /api/payments`
- View pending payment approvals: `GET /api/payments/pending-approvals`
- Approve payments: `POST /api/payments/{paymentId}/approve`
- Disapprove payments: `POST /api/payments/{paymentId}/disapprove`
- View customer bill, payment, and notification history.

Finance cannot:

- Create staff users.
- Activate or deactivate users.
- Approve self-registered customers.
- Create tariffs.
- Capture meter readings.

### Does Finance Do Anything Admin Cannot Do?

In this system, no. Admin can do the bill and payment approval actions that Finance can do. Finance exists because, in a real organization, managers usually separate duties:

- Admin controls setup and system administration.
- Finance controls financial review.
- Operator controls field meter reading.
- Customer controls self-service bill viewing and payment submission.

Important nuance: Admin also cannot capture meter readings in the current code. `POST /api/meter-readings` is restricted to `ROLE_OPERATOR` only. This is good separation of duties because the person managing the system should not also be the one entering field consumption data.

## 9. How To Use Tariffs And See Their Impact

A tariff is the pricing rule used by the bill-generation trigger. When a meter reading is inserted, MySQL chooses the latest tariff where:

```text
tariff_versions.meter_type = meter.meter_type
tariff_versions.effective_from <= reading_date
```

Then it calculates:

```text
unitsConsumed = currentReading - previousReading
amountBeforeTax = (unitsConsumed * unitPrice) + fixedServiceCharge
taxAmount = amountBeforeTax * vatPercent / 100
totalAmount = amountBeforeTax + taxAmount
```

### Scenario: Show Managers The Tariff Impact

Use two meters with the same consumption, but different tariff conditions.

First, create or confirm a tariff:

```http
POST /api/tariffs
```

Example body:

```json
{
  "meterType": "WATER",
  "tariffType": "FLAT",
  "unitPrice": 82.00,
  "fixedServiceCharge": 1100.00,
  "vatPercent": 18.00,
  "latePenaltyPercent": 5.00,
  "paymentDueDays": 15,
  "effectiveFrom": "2026-06-05",
  "versionNumber": 20
}
```

Then capture a reading:

```json
{
  "meterId": 1,
  "previousReading": 100.00,
  "currentReading": 150.00
}
```

That means:

```text
unitsConsumed = 50
amountBeforeTax = (50 * 82) + 1100 = 5100
taxAmount = 5100 * 18 / 100 = 918
totalAmount = 5100 + 918 = 6018
```

Now create a more expensive tariff for the same meter type, effective today, with a newer version:

```json
{
  "meterType": "WATER",
  "tariffType": "FLAT",
  "unitPrice": 120.00,
  "fixedServiceCharge": 1500.00,
  "vatPercent": 18.00,
  "latePenaltyPercent": 7.00,
  "paymentDueDays": 15,
  "effectiveFrom": "2026-06-05",
  "versionNumber": 21
}
```

Capture the same 50 units on a different meter, because the system allows only one reading per meter per month:

```json
{
  "meterId": 2,
  "previousReading": 100.00,
  "currentReading": 150.00
}
```

New calculation:

```text
unitsConsumed = 50
amountBeforeTax = (50 * 120) + 1500 = 7500
taxAmount = 7500 * 18 / 100 = 1350
totalAmount = 7500 + 1350 = 8850
```

This shows the business impact clearly:

```text
Old tariff bill = 6018 FRW
New tariff bill = 8850 FRW
Difference = 2832 FRW
```

### Important Tariff Notes

- A future tariff will not affect today's bill. It only applies when the reading date reaches that future date.
- The current API uses the server date as `readingDate`, so to affect today's generated bills, the tariff must have `effectiveFrom` equal to today or earlier.
- The API currently blocks creating past tariffs, so for demos use `effectiveFrom` as today's date.
- `TIER_BASED` exists as an enum, but the current database formula still calculates like a flat tariff. Present it as a future-supported tariff type unless tier logic is implemented.
- To compare tariff impact in the same month, use different meters, because one meter can only have one reading per month.

## 10. How To Generate An Electricity Bill

An electricity bill is generated the same way as a water bill. The difference is that the meter must have:

```text
meterType = ELECTRICITY
```

### Electricity Bill Demo Steps

1. Login as Admin.

2. Make sure there is an active customer:

```http
POST /api/customers
```

3. Create an electricity meter for that customer:

```http
POST /api/meters
```

Example:

```json
{
  "meterNumber": "MTR-ELC-DEMO1",
  "meterType": "ELECTRICITY",
  "installationDate": "2026-06-05",
  "customerId": 1
}
```

4. Make sure there is an electricity tariff:

```http
GET /api/tariffs
```

If there is no `ELECTRICITY` tariff effective today or earlier, create one:

```http
POST /api/tariffs
```

Example:

```json
{
  "meterType": "ELECTRICITY",
  "tariffType": "FLAT",
  "unitPrice": 135.00,
  "fixedServiceCharge": 1750.00,
  "vatPercent": 18.00,
  "latePenaltyPercent": 7.50,
  "paymentDueDays": 12,
  "effectiveFrom": "2026-06-05",
  "versionNumber": 30
}
```

5. Login as Operator and capture the electricity reading:

```http
POST /api/meter-readings
```

Example:

```json
{
  "meterId": 5,
  "previousReading": 200.00,
  "currentReading": 260.00
}
```

6. The MySQL trigger automatically creates the electricity bill as `PENDING_APPROVAL`.

7. Login as Finance or Admin and view the bill:

```http
GET /api/bills
```

8. Approve the bill:

```http
POST /api/bills/{billId}/approve
```

9. Login as Customer and view it:

```http
GET /api/me/bills
```

Manager-friendly explanation:

"Water and electricity use the same billing engine. The meter type decides which tariff is selected. If the meter is `ELECTRICITY`, the trigger searches for the latest electricity tariff and calculates the bill from the electricity units consumed."
