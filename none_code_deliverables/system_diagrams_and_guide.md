# 📊 Utility Billing System — Diagrams & Complete Guide

---

## 1. Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    ROLES {
        BIGINT id PK
        VARCHAR name "ROLE_ADMIN | ROLE_OPERATOR | ROLE_FINANCE | ROLE_CUSTOMER"
        BOOLEAN deleted
    }

    USERS {
        BIGINT id PK
        VARCHAR full_names
        VARCHAR email UK
        VARCHAR phone_number UK
        VARCHAR password "BCrypt hashed"
        VARCHAR status "ACTIVE | INACTIVE"
        BIGINT role_id FK
        BOOLEAN deleted
    }

    CUSTOMERS {
        BIGINT id PK
        VARCHAR full_names
        VARCHAR national_id UK "16 digits"
        VARCHAR email UK
        VARCHAR phone_number UK
        VARCHAR address
        VARCHAR status "ACTIVE | INACTIVE"
        BOOLEAN deleted
    }

    METERS {
        BIGINT id PK
        VARCHAR meter_number UK
        VARCHAR meter_type "WATER | ELECTRICITY"
        DATE installation_date
        VARCHAR status "ACTIVE | INACTIVE"
        BIGINT customer_id FK
        BOOLEAN deleted
    }

    METER_READINGS {
        BIGINT id PK
        BIGINT meter_id FK
        DECIMAL previous_reading
        DECIMAL current_reading
        DATE reading_date
        INT reading_month
        INT reading_year
        BOOLEAN deleted
    }

    TARIFF_VERSIONS {
        BIGINT id PK
        VARCHAR meter_type "WATER | ELECTRICITY"
        VARCHAR tariff_type "FLAT_RATE | TIER_BASED"
        DECIMAL unit_price
        DECIMAL fixed_service_charge
        DECIMAL vat_percent
        DECIMAL late_penalty_percent
        INT payment_due_days
        DATE effective_from
        INT version_number
        BOOLEAN deleted
    }

    BILLS {
        BIGINT id PK
        VARCHAR bill_reference UK
        BIGINT customer_id FK
        BIGINT meter_id FK
        BIGINT reading_id FK
        INT billing_month
        INT billing_year
        DECIMAL amount_before_tax
        DECIMAL tax_amount
        DECIMAL total_amount
        DECIMAL penalty_amount
        DECIMAL outstanding_balance
        BOOLEAN penalty_applied
        VARCHAR status "PENDING_APPROVAL | APPROVED | REJECTED | PARTIALLY_PAID | OVERDUE | PAID"
        DATETIME generated_at
        DATETIME due_date
        BOOLEAN deleted
    }

    PAYMENTS {
        BIGINT id PK
        BIGINT bill_id FK
        DECIMAL amount_paid
        VARCHAR payment_method "CASH | MOBILE_MONEY | BANK_TRANSFER"
        DATETIME payment_date
        VARCHAR status "PENDING_APPROVAL | APPROVED | REJECTED"
        DECIMAL previous_outstanding_balance
        DECIMAL remaining_outstanding_balance
        DECIMAL total_paid_so_far
        DECIMAL late_penalty_added
        VARCHAR bill_status_after_payment
        VARCHAR payment_outcome
        VARCHAR message
        VARCHAR rejection_reason
        DATETIME reviewed_at
        BOOLEAN deleted
    }

    NOTIFICATIONS {
        BIGINT id PK
        BIGINT customer_id FK
        BIGINT bill_id FK
        VARCHAR message
        VARCHAR channel "EMAIL"
        DATETIME created_at
        BOOLEAN sent
        BOOLEAN deleted
    }

    ROLES ||--o{ USERS : "has many"
    CUSTOMERS ||--o{ METERS : "has many"
    METERS ||--o{ METER_READINGS : "has many"
    METER_READINGS ||--|| BILLS : "creates one"
    CUSTOMERS ||--o{ BILLS : "has many"
    METERS ||--o{ BILLS : "referenced by"
    BILLS ||--o{ PAYMENTS : "has many"
    CUSTOMERS ||--o{ NOTIFICATIONS : "receives many"
    BILLS ||--o{ NOTIFICATIONS : "triggers"
```

---

## 2. Spring Boot System Flow Diagram

```mermaid
flowchart TD
    CLIENT(["👤 Client\n(Swagger / Postman / App)"])

    subgraph SECURITY ["🔐 Spring Security Layer"]
        JF["JwtAuthFilter\n(intercepts every request)"]
        JS["JwtService\n(validates token, extracts email)"]
        UDS["CustomUserDetailsService\n(loads user from DB)"]
        SC["SecurityConfig\n(public vs protected routes)"]
        PA["@PreAuthorize\n(role check per endpoint)"]
    end

    subgraph AUTH ["🔑 Authentication — /api/auth"]
        A1["POST /api/auth/signup\n(ROLE_CUSTOMER self-register)"]
        A2["POST /api/auth/login\n(returns JWT token)"]
        A3["POST /api/auth/users\n(Admin creates staff)"]
        A4["GET /api/auth/users\n(Admin lists users)"]
        A5["PATCH /api/auth/users/:id/status\n(Admin activate/deactivate)"]
    end

    subgraph CUSTOMER_MGMT ["👥 Customer Management — /api/customers"]
        C1["POST /api/customers\n(Admin creates active customer)"]
        C2["GET /api/customers\n(Admin/Finance/Operator view)"]
        C3["GET /api/customers/pending-approvals\n(Admin sees self-signup queue)"]
        C4["POST /api/customers/:id/approve\n(Admin approves self-signup)"]
        C5["PATCH /api/customers/:id/status\n(Admin activate/deactivate)"]
    end

    subgraph METER_MGMT ["⚡ Meter Management — /api/meters"]
        M1["POST /api/meters\n(Admin/Operator creates meter)"]
        M2["GET /api/meters\n(Admin/Finance/Operator)"]
        M3["GET /api/customers/:id/meters"]
        M4["PATCH /api/meters/:id/status\n(Admin only)"]
    end

    subgraph READINGS ["📖 Meter Readings — /api/meter-readings"]
        R1["POST /api/meter-readings\n(Operator captures reading)"]
        R2["GET /api/meter-readings\n(Admin/Finance/Operator)"]
    end

    subgraph DB_TRIGGER ["🗄️ MySQL Trigger — Auto Bill Generation"]
        T1["trg_generate_bill_from_reading\nFIRES after INSERT on meter_readings"]
        T2["Looks up customer + meter type"]
        T3["Finds applicable tariff version\n(latest effectiveFrom ≤ reading date)"]
        T4["Calculates: units × unitPrice + fixedCharge + VAT"]
        T5["Inserts bill as PENDING_APPROVAL"]
        T6["Inserts notification record"]
    end

    subgraph TARIFFS ["💰 Tariff Config — /api/tariffs"]
        TAR1["POST /api/tariffs\n(Admin only, today or future date)"]
        TAR2["GET /api/tariffs\n(Admin/Finance)"]
    end

    subgraph BILLING ["🧾 Billing — /api/bills"]
        B1["GET /api/bills\n(Admin/Finance see all)"]
        B2["POST /api/bills/:id/approve\n(Admin/Finance)"]
        B3["POST /api/bills/:id/disapprove\n(Admin/Finance)"]
        B4["GET /api/me/bills\n(Customer sees own)"]
    end

    subgraph PAYMENTS ["💳 Payments — /api/payments"]
        P1["POST /api/payments\n(Customer submits payment)"]
        P2["GET /api/payments\n(Admin/Finance all payments)"]
        P3["GET /api/payments/pending-approvals\n(Admin/Finance review queue)"]
        P4["POST /api/payments/:id/approve\n(Admin/Finance — updates balance)"]
        P5["POST /api/payments/:id/disapprove\n(Admin/Finance)"]
        P6["GET /api/me/payments\n(Customer sees own)"]
    end

    subgraph PAYMENT_LOGIC ["⚙️ Payment Approval Logic (Java Service)"]
        PL1["Check if payment is late → apply penalty once"]
        PL2["Deduct amount from outstanding balance"]
        PL3["If balance = 0 → mark bill PAID"]
        PL4["trg_process_payment trigger also recalculates"]
        PL5["Save notification + attempt SMTP email"]
    end

    subgraph NOTIFICATIONS ["🔔 Notifications — /api/me/notifications"]
        N1["GET /api/me/notifications\n(Customer sees own)"]
        N2["GET /api/customers/:id/notifications\n(Admin/Finance)"]
    end

    subgraph EMAIL ["📧 NotificationService"]
        E1["sendBillGeneratedEmail"]
        E2["sendPaymentApprovedEmail"]
        E3["sendCustomerActivatedEmail"]
        E4["Gmail SMTP\n(silent fail if not configured)"]
    end

    CLIENT --> JF
    JF --> JS
    JS --> UDS
    JF --> SC
    SC --> PA

    PA --> AUTH
    PA --> CUSTOMER_MGMT
    PA --> METER_MGMT
    PA --> READINGS
    PA --> TARIFFS
    PA --> BILLING
    PA --> PAYMENTS
    PA --> NOTIFICATIONS

    R1 --> T1
    T1 --> T2 --> T3 --> T4 --> T5 --> T6
    T5 --> BILLING
    T6 --> NOTIFICATIONS
    T5 --> E1

    P4 --> PL1 --> PL2 --> PL3 --> PL4
    PL3 --> PL5
    PL5 --> E2

    E1 & E2 & E3 --> E4

    C1 & C4 --> E3
```

---

## 3. 🎤 How To Pitch This To Managers

### Opening (30 seconds)
> *"This system digitizes the entire utility billing lifecycle for water and electricity services — from customer registration and meter installation all the way to automated invoicing, payment collection, and audit trails. Everything that was done manually or on spreadsheets is now tracked, approved, and auditable in one platform."*

### Core Value Points (explain one at a time)

| What to say | What it means to a manager |
|---|---|
| **"Bills are generated automatically"** | No human calculates bills — the database trigger fires the moment a meter reading is captured. Zero billing errors. |
| **"Every action requires role-based approval"** | Admin, Finance, Operator, and Customer each have exactly what they need — nothing more. Prevents fraud and unauthorized changes. |
| **"Finance approves bills AND payments before money moves"** | Dual-control on financial transactions. No payment reduces a balance until Finance has reviewed it. |
| **"Tariffs are versioned and date-controlled"** | When the government changes the electricity rate, you create a new tariff version with a future date. Old bills keep old rates. New bills automatically pick up the new rate. |
| **"Late penalties are automatic"** | If a customer pays after the due date, the system adds the penalty automatically when Finance approves — no manual calculation. |
| **"Notifications go out by email and are stored in the database"** | Even if email fails, the notification is saved. Customers always have a record of their bills and payments. |
| **"Every API is documented in Swagger"** | Developers, testers, and examiners can test every endpoint directly from the browser — no additional tooling needed. |

### Closing line
> *"The system is built on industry-standard Spring Boot with JWT security, MySQL, and full API documentation. It is ready to be extended with a web or mobile frontend, or integrated into existing portals."*

---

## 4. 💼 FINANCE Role — What They Do & What Admin Cannot Do

### What Finance CAN do

| Action | Endpoint |
|---|---|
| View all customers | `GET /api/customers` |
| View all meters | `GET /api/meters` |
| View all meter readings | `GET /api/meter-readings` |
| View all tariffs | `GET /api/tariffs` |
| View all bills | `GET /api/bills` |
| **Approve a bill** | `POST /api/bills/{billId}/approve` |
| **Disapprove a bill** | `POST /api/bills/{billId}/disapprove` |
| View all payments | `GET /api/payments` |
| View pending payment approvals | `GET /api/payments/pending-approvals` |
| **Approve a payment** | `POST /api/payments/{paymentId}/approve` |
| **Disapprove a payment** | `POST /api/payments/{paymentId}/disapprove` |
| View customer bills | `GET /api/customers/{id}/bills` |
| View customer payments | `GET /api/customers/{id}/payments` |
| View customer notifications | `GET /api/customers/{id}/notifications` |

### What Finance CANNOT do (Admin only)

| Action blocked for Finance |
|---|
| Create staff users (`POST /api/auth/users`) |
| Activate/deactivate users (`PATCH /api/auth/users/:id/status`) |
| Create a customer (`POST /api/customers`) |
| Approve self-registered customers (`POST /api/customers/:id/approve`) |
| Activate/deactivate customers (`PATCH /api/customers/:id/status`) |
| Create meters (`POST /api/meters`) |
| Activate/deactivate meters (`PATCH /api/meters/:id/status`) |
| Create tariff versions (`POST /api/tariffs`) |

### Does Finance have anything Admin cannot do?

> **No** — Admin is the superuser and can do everything Finance can do, plus more. However, in a real organisation, Finance would be the *only* person who approves bills and payments on a day-to-day basis. Admin retains override power but would not normally process financial reviews.

### The separation in plain language
- **Admin** = IT/Operations manager who configures the system (users, meters, tariffs, customers)
- **Finance** = Accountant who reviews and approves what the system generates (bills and payments)
- **Operator** = Field worker who reads meters
- **Customer** = End user who pays their bill

---

## 5. 📐 Tariff Scenario — How Tariffs Actually Affect Your Bills

### The Rule
When a meter reading is captured, the MySQL trigger looks for the **latest tariff** where:
- `meter_type` matches the meter (WATER or ELECTRICITY)
- `effective_from` is **on or before** the reading date

So whichever tariff was active on the day the reading was taken is the one used for billing.

---

### Step-by-Step Scenario (Water Example)

**Setup:** You have a WATER customer and you created 3 tariff versions:

| Version | Meter Type | Unit Price | Fixed Charge | VAT% | Late Penalty% | Payment Due Days | Effective From |
|---|---|---|---|---|---|---|---|
| v1 | WATER | 100 FRW | 500 FRW | 18% | 5% | 15 days | 2025-01-01 |
| v2 | WATER | 150 FRW | 700 FRW | 18% | 10% | 30 days | 2025-06-01 |
| v3 | WATER | 200 FRW | 1000 FRW | 18% | 15% | 30 days | 2026-01-01 |

**Reading captured today (June 5, 2026):**
- Previous reading: `1000`
- Current reading: `1050`
- Units consumed: **50 units**

**Which tariff is chosen?**
The trigger picks **v3** (effectiveFrom = 2026-01-01 ≤ 2026-06-05 ✅, and it's the latest).

**Bill calculation:**
```
Amount before tax = (50 × 200) + 1000  = 11,000 FRW
VAT              = 11,000 × 18 / 100   = 1,980 FRW
Total amount     = 11,000 + 1,980      = 12,980 FRW
Due date         = today + 30 days     = July 5, 2026
```

**Now simulate changing tariffs:**
If you create a **new reading for a meter** (on a different month) and change `effectiveFrom` of a new tariff to today, the next bill will use that new tariff — the old bill is unaffected.

**To see the impact in Swagger:**
1. `POST /api/tariffs` — create a new tariff version with `effectiveFrom` = today
2. `POST /api/meter-readings` — capture a new reading for a meter
3. `GET /api/bills` — the new bill shows the new calculation
4. Compare old bills vs new bills — different `totalAmount` values prove the tariff worked

---

## 6. ⚡ How To Get An Electricity Bill (No Code Changes Needed)

The system already supports electricity fully. You just need to set up the data correctly using Swagger. Follow these exact steps:

---

### Step 1 — Login as Admin
```
POST /api/auth/login
{
  "email": "admin@utility.rw",
  "password": "ICEman123"
}
```
Copy the token. Click **Authorize** in Swagger and paste: `Bearer <your_token>`

---

### Step 2 — Create an Electricity Tariff
```
POST /api/tariffs
{
  "meterType": "ELECTRICITY",
  "tariffType": "FLAT_RATE",
  "unitPrice": 200,
  "fixedServiceCharge": 1500,
  "vatPercent": 18,
  "latePenaltyPercent": 10,
  "paymentDueDays": 30,
  "effectiveFrom": "2026-06-05",
  "versionNumber": 1
}
```
> ⚠️ `effectiveFrom` must be **today or in the future** for new tariffs via the API.

---

### Step 3 — Create a Customer (or use existing one)
```
POST /api/customers
{
  "fullNames": "Alice Umutoni",
  "nationalId": "1199870012345678",
  "email": "alice@example.rw",
  "phoneNumber": "0788000001",
  "address": "Kigali, Gasabo"
}
```
Note the `id` returned (e.g., `id: 5`).

---

### Step 4 — Create an Electricity Meter for that Customer
```
POST /api/meters
{
  "meterNumber": "MTR-ELC-0099",
  "meterType": "ELECTRICITY",
  "installationDate": "2026-01-01",
  "customerId": 5
}
```
Note the meter `id` returned (e.g., `id: 3`).

---

### Step 5 — Login as Operator
```
POST /api/auth/login
{
  "email": "operator@utility.rw",
  "password": "ICEman123"
}
```
Authorize with the new token.

---

### Step 6 — Capture an Electricity Meter Reading
```
POST /api/meter-readings
{
  "meterId": 3,
  "previousReading": 0,
  "currentReading": 120
}
```
> The MySQL trigger **fires immediately** and creates the electricity bill automatically.

---

### Step 7 — Login as Finance and Approve the Bill
```
POST /api/auth/login  (finance@utility.rw / ICEman123)

GET /api/bills        ← find the new electricity bill, copy the billId

POST /api/bills/{billId}/approve
```

---

### Step 8 — Login as Customer and Pay
```
POST /api/auth/login  (alice@example.rw / ICEman123)

GET /api/me/bills     ← see the electricity bill, copy the billReference

POST /api/payments
{
  "billReference": "BILL-XXXXXXXX",
  "amountPaid": 5000,
  "paymentMethod": "MOBILE_MONEY",
  "paymentDate": "2026-06-05T10:00:00"
}
```

---

### Step 9 — Finance Approves the Payment
```
POST /api/auth/login  (finance@utility.rw / ICEman123)
GET /api/payments/pending-approvals
POST /api/payments/{paymentId}/approve
```
→ Outstanding balance updates, notification is created, email attempt is made.

---

### ✅ Electricity Bill Calculation (for the reading above)
```
Units consumed       = 120 - 0           = 120 kWh
Amount before tax    = (120 × 200) + 1500 = 25,500 FRW
VAT (18%)            = 25,500 × 0.18     = 4,590 FRW
Total bill amount    = 25,500 + 4,590    = 30,090 FRW
```

The system handles WATER and ELECTRICITY identically — the **meter type** on the meter determines which tariff version gets used.
