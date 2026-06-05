# Utility Billing System Exam Guide

## 1. Final Assessment Verdict

This project is a Spring Boot backend solution for the WASAC/REG Utility Billing System assessment. It implements the required backend workflow with JWT security, role-based access, customer and meter management, meter readings, automatic bill generation, payment approval, MySQL routines, notifications, Swagger documentation, and seeded demo data.

Overall status: mostly implemented and ready to present.

Main limitation to explain honestly: the project has a `TIER_BASED` tariff enum value, but actual bill calculation currently uses one flat `unitPrice` plus fixed service charge and VAT. For the exam, present the implemented tariff behavior as flat tariff billing. If the examiner specifically requires tier slabs, that is the one feature still needing extra implementation.

Other practical notes:
- No frontend is required by the question paper.
- Email delivery is implemented, but real sending requires your own Gmail address and Gmail app password.
- SMS/app delivery is not implemented; the system uses stored notifications plus email.
- The old Maven wrapper is incomplete because `.mvn/wrapper/maven-wrapper.properties` is missing. Use installed Maven with `JAVA_HOME` set.

## 2. Current Local Setup

The project has been changed from PostgreSQL to MySQL.

Database defaults:

| Item | Value |
| --- | --- |
| DBMS | MySQL 8 |
| Database | `utility_billing_db` |
| Username | `root` |
| Password | `root` |
| Server port | `8080` |
| Swagger | `http://localhost:8080/swagger-ui.html` |

Important changed files:

| File | Purpose |
| --- | --- |
| `pom.xml` | Uses `mysql-connector-j` instead of PostgreSQL driver |
| `src/main/resources/application.properties` | MySQL URL, root/root credentials, SMTP env variables |
| `src/main/resources/schema.sql` | MySQL triggers, procedure/cursor, and bill-details view |
| `scripts/reset_mysql_db.ps1` | Drops and recreates the MySQL database |
| `scripts/mysql_seed_demo.sql` | Seeds users, customer, meters, tariffs, readings, bills, payments, notifications |
| `utility_billing_db_mysql_backup.sql` | MySQL backup of the verified seeded database |
| `PROJECT_EXAM_GUIDE.md` | This exam explanation file |

## 3. Seeded Login Credentials

All passwords are stored encrypted with BCrypt in the database.

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@utility.rw` | `ICEman123` |
| Finance | `finance@utility.rw` | `ICEman123` |
| Operator | `operator@utility.rw` | `ICEman123` |
| Customer | `customer@utility.rw` | `ICEman123` |

Use `/api/auth/login` in Swagger, copy the JWT token, then click Swagger `Authorize` and paste:

```text
Bearer <token>
```

## 4. How To Run On This PC

If Maven complains about `JAVA_HOME`, run PowerShell like this:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn spring-boot:run
```

Then open:

```text
http://localhost:8080/swagger-ui.html
```

To recreate the database from zero:

```powershell
.\scripts\reset_mysql_db.ps1
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn test
cmd /c "mysql -uroot -proot utility_billing_db < scripts\mysql_seed_demo.sql"
```

`mvn test` starts the Spring context, lets Hibernate create the tables, runs `schema.sql`, and seeds the permanent admin account. The MySQL seed script then inserts the richer demo data.

## 5. SMTP Settings To Change

The app uses Gmail SMTP. The old friend email/password has been removed from active config.

Set these before starting the app if you want real emails to send:

```powershell
$env:SMTP_EMAIL='your_email@gmail.com'
$env:SMTP_APP_PASSWORD='your gmail app password'
```

Use a Gmail App Password, not your normal Gmail password.

Other settings you may change:

| Setting | Why |
| --- | --- |
| `DB_USERNAME`, `DB_PASSWORD`, `DB_URL` | If your MySQL credentials or host are different |
| `SERVER_PORT` | If port 8080 is already used |
| `JWT_SECRET` | Use your own secret for production/demo security |
| `JWT_EXPIRATION_MS` | Change token lifetime |

## 6. Project Architecture Flow

1. User signs up or logs in through `/api/auth`.
2. Login returns a JWT.
3. JWT is sent on protected API calls.
4. Spring Security checks authentication.
5. `@PreAuthorize` checks the user role.
6. Controller receives the request.
7. Service applies business rules and transactions.
8. Repository saves or reads data using Spring Data JPA.
9. Hibernate persists records in MySQL.
10. MySQL triggers run for bill generation and payment approval.
11. Notifications are stored in the `notifications` table.
12. `NotificationService` attempts to send email through SMTP.
13. Swagger documents and tests the APIs.

## 7. What Each User Does

### ROLE_ADMIN

Admin controls the whole system.

Main actions:
- Create staff users: admin, finance, operator.
- List users.
- Activate or deactivate users.
- Create customers directly.
- Approve self-registered customers.
- Activate or deactivate customers.
- Create meters.
- Activate or deactivate meters.
- Configure tariffs.
- View bills.
- Approve or disapprove bills.
- View and approve payments.

Important endpoints:

| Endpoint | Purpose |
| --- | --- |
| `POST /api/auth/users` | Create staff user |
| `GET /api/auth/users` | List users |
| `PATCH /api/auth/users/{userId}/status` | Activate/deactivate user |
| `POST /api/customers` | Create active customer |
| `GET /api/customers/pending-approvals` | See inactive self-signup customers |
| `POST /api/customers/{customerId}/approve` | Approve customer |
| `POST /api/tariffs` | Create tariff version |
| `POST /api/bills/{billId}/approve` | Approve bill |
| `POST /api/payments/{paymentId}/approve` | Approve payment |

### ROLE_OPERATOR

Operator handles meter work.

Main actions:
- View customers and meters.
- Create meters if authorized.
- Capture monthly meter readings.
- View captured readings.

Important endpoints:

| Endpoint | Purpose |
| --- | --- |
| `GET /api/customers` | See customers |
| `GET /api/meters` | See meters |
| `POST /api/meter-readings` | Capture reading |
| `GET /api/meter-readings` | View readings |

When the operator captures a reading, MySQL trigger `trg_generate_bill_from_reading` creates the bill automatically.

### ROLE_FINANCE

Finance reviews money-related work.

Main actions:
- View customers, meters, readings, tariffs.
- View all bills.
- Approve or disapprove bills.
- View payment submissions.
- Approve or disapprove payments.

Important endpoints:

| Endpoint | Purpose |
| --- | --- |
| `GET /api/bills` | View generated bills |
| `POST /api/bills/{billId}/approve` | Approve bill |
| `POST /api/bills/{billId}/disapprove` | Reject bill |
| `GET /api/payments/pending-approvals` | See payments waiting review |
| `POST /api/payments/{paymentId}/approve` | Approve payment |
| `POST /api/payments/{paymentId}/disapprove` | Reject payment |

### ROLE_CUSTOMER

Customer uses the self-service side.

Main actions:
- Sign up.
- Login after admin approval.
- View own bills.
- Submit partial or full payments.
- View own payment history.
- View own notifications.

Important endpoints:

| Endpoint | Purpose |
| --- | --- |
| `POST /api/auth/signup` | Public customer registration |
| `POST /api/auth/login` | Login |
| `GET /api/me/bills` | View own bills |
| `POST /api/payments` | Submit payment |
| `GET /api/me/payments` | View own payment history |
| `GET /api/me/notifications` | View own notifications |

## 8. Feature Explanation

### User Management And JWT Security

The project uses Spring Security, JWT, and BCrypt.

Implemented rules:
- Signup and login exist.
- Public endpoints are only `/api/auth/**`, Swagger, API docs, and `/error`.
- All other endpoints need authentication.
- Users have full names, email, phone number, password, status, and role.
- Inactive users cannot log in.
- Passwords are encrypted with BCrypt.
- `@PreAuthorize` restricts APIs by role.

### Customer Management

Customers have:
- Full names
- National ID
- Email
- Phone number
- Address
- Status

Implemented rules:
- Duplicate national ID is blocked.
- Duplicate customer email is blocked.
- Duplicate customer phone is blocked.
- Inactive customers cannot receive bills.
- Self-registered customers start inactive until admin approval.

### Meter Management

Meters have:
- Meter number
- Meter type: WATER or ELECTRICITY
- Installation date
- Status
- Customer relationship

Implemented rules:
- Meter number is unique.
- One customer may have many meters.
- Future installation date is rejected.
- Inactive meters cannot receive readings.

### Meter Reading Management

Readings have:
- Meter
- Previous reading
- Current reading
- Reading date
- Reading month/year

Implemented rules:
- Current reading must be greater than previous reading.
- One reading per meter per month/year.
- Meter must be active.
- Customer must be active.
- Reading date uses the server date.

### Tariff, Tax, And Penalty

Tariffs have:
- Meter type
- Tariff type
- Unit price
- Fixed service charge
- VAT percent
- Late penalty percent
- Payment due days
- Effective date
- Version number

Implemented rules:
- Tariffs are versioned per meter type.
- New tariff from API must be today or future.
- Billing chooses the latest tariff effective on or before the reading date.
- Late payment penalty is applied once when payment is approved after due date.

Limitation:
- Actual calculation is flat tariff only: `(units * unitPrice) + fixedServiceCharge + VAT`.
- Tier-based slab calculation is not implemented yet.

### Bill Generation

Bill generation is automatic.

Flow:
1. Operator inserts valid meter reading through API.
2. MySQL trigger `trg_generate_bill_from_reading` runs.
3. Trigger finds customer, meter type, and active tariff.
4. Trigger calculates units consumed.
5. Trigger calculates amount before tax.
6. Trigger calculates VAT.
7. Trigger creates a bill in `PENDING_APPROVAL`.
8. Trigger inserts a notification message.
9. Java service sends a detailed email if SMTP works.

### Bill Approval

Bills must be reviewed before payment.

Rules:
- New bills start as `PENDING_APPROVAL`.
- Admin or Finance approves bill.
- Approved bill becomes payable.
- Rejected bill cannot be paid.

### Payment Processing

Payments have:
- Bill reference
- Amount paid
- Method
- Payment date
- Approval status
- Balance information

Implemented rules:
- Customers can pay only their own bills.
- Bill must be approved before payment.
- Partial payments are supported.
- Full payments are supported.
- Pending payments do not reduce balance until Finance/Admin approval.
- Approved payment updates outstanding balance.
- Bill becomes `PAID` when outstanding balance reaches zero.
- Late approved payment can apply a one-time penalty.

### Database Routines And Messaging

Implemented MySQL routines:

| Routine | Type | Purpose |
| --- | --- | --- |
| `trg_generate_bill_from_reading` | Trigger | Creates bill and notification after reading insert |
| `trg_process_payment` | Trigger | Recalculates bill balance after payment approval and notifies on full payment |
| `sp_notify_fully_paid_bills` | Stored procedure with cursor | Loops through paid bills and inserts notification messages |
| `vw_bill_details` | View | Shows bill reference, customer, meter, amount, balance, status, dates |

Message format used:

```text
Dear <CustomerName>, Your <Month>/<Year> utility bill of <Amount> FRW has been successfully processed.
```

## 9. Database Tables

Main tables:

| Table | Purpose |
| --- | --- |
| `roles` | Stores `ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_FINANCE`, `ROLE_CUSTOMER` |
| `users` | Login users with encrypted passwords |
| `customers` | Utility customer profile |
| `meters` | Water/electricity meters assigned to customers |
| `meter_readings` | Monthly meter readings |
| `tariff_versions` | Tariff versions by meter type |
| `bills` | Generated utility bills |
| `payments` | Customer payment submissions and approvals |
| `notifications` | Stored customer notification messages |

Relationships:
- One role has many users.
- One customer has many meters.
- One meter has many meter readings.
- One reading creates one bill.
- One customer has many bills.
- One bill has many payments.
- One customer has many notifications.

## 10. Seeded Demo Data

The database was seeded with:
- 4 users
- 1 customer
- 2 meters
- 2 tariffs
- 2 readings
- 2 bills
- 2 payments
- 3 notifications

Current seeded bill examples:

| Meter | Type | Amount | Balance | Status |
| --- | --- | ---: | ---: | --- |
| `MTR-WTR-0001` | WATER | `5605.00` | `2605.00` | `PARTIALLY_PAID` |
| `MTR-ELC-0001` | ELECTRICITY | `19470.00` | `0.00` | `PAID` |

Bill references are generated dynamically, so use `GET /api/bills` or this SQL:

```sql
SELECT * FROM vw_bill_details ORDER BY generated_at DESC;
```

## 11. Good Exam Demo Flow

1. Open Swagger.
2. Login as admin.
3. Show users with `GET /api/auth/users`.
4. Show customers with `GET /api/customers`.
5. Show meters with `GET /api/meters`.
6. Show tariffs with `GET /api/tariffs`.
7. Show bills with `GET /api/bills`.
8. Login as customer.
9. Show own bills with `GET /api/me/bills`.
10. Submit a payment with `POST /api/payments`.
11. Login as finance.
12. Open `GET /api/payments/pending-approvals`.
13. Approve payment with `POST /api/payments/{paymentId}/approve`.
14. Login as customer again.
15. Show `GET /api/me/payments`.
16. Show `GET /api/me/notifications`.
17. In MySQL, show:

```sql
SELECT * FROM vw_bill_details;
SHOW TRIGGERS;
SHOW PROCEDURE STATUS WHERE Db='utility_billing_db';
```

## 12. Assessment Checklist Mapping

| Assessment Requirement | Status |
| --- | --- |
| ERD/database schema | Implemented through JPA entities and deliverable SVG |
| Spring Boot backend | Implemented |
| Spring Data JPA/Hibernate | Implemented |
| JWT authentication | Implemented |
| Role-based authorization | Implemented |
| Signup/login | Implemented |
| User status active/inactive | Implemented |
| Customer CRUD/management | Implemented |
| Duplicate customer prevention | Implemented |
| Meter assignment | Implemented |
| Active/inactive meter rule | Implemented |
| Meter reading capture | Implemented |
| Current > previous reading | Implemented |
| One reading per meter/month/year | Implemented |
| Tariff versioning | Implemented |
| VAT/tax calculation | Implemented |
| Late payment penalty | Implemented |
| Flat tariff billing | Implemented |
| Tier-based tariff billing | Not fully implemented |
| Bill generation | Implemented by MySQL trigger |
| Payment processing | Implemented |
| Partial/full payments | Implemented |
| Outstanding balance update | Implemented |
| Mark bill PAID | Implemented |
| Notification on bill generation | Implemented |
| Notification on full payment | Implemented |
| Stored procedure with cursor | Implemented |
| Bill details view | Implemented |
| Swagger UI docs | Implemented |
| Postman collection | Present |
| Frontend | Not required |

## 13. What To Say If Asked About Missing Parts

Say this:

```text
The backend implements the required workflow, JWT security, role permissions, MySQL routines, payment processing, notifications, Swagger documentation, and sample data. The only limited part is tier-based tariff calculation: the enum exists, but the current formula is flat-rate. For this version I demonstrate flat tariff billing, which is one of the tariff modes required by the assessment.
```

## 14. Files To Show The Examiner

| File | What it proves |
| --- | --- |
| `src/main/java/rw/utility/utility_billing_system/model` | JPA entity/POJO design |
| `src/main/java/rw/utility/utility_billing_system/repository` | Repository interfaces |
| `src/main/java/rw/utility/utility_billing_system/service` | Business rules |
| `src/main/java/rw/utility/utility_billing_system/controller` | API endpoints |
| `src/main/java/rw/utility/utility_billing_system/security` | JWT and role security |
| `src/main/resources/schema.sql` | MySQL triggers, cursor procedure, view |
| `src/main/resources/application.properties` | MySQL, SMTP, JWT, Swagger config |
| `none_code_deliverables` | ERD, flow, checklist documentation |
| `postman` | API testing collection |
