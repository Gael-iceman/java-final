# Utility Billing System

Spring Boot backend for the WASAC/REG Utility Billing System integrated assessment.

Use [PROJECT_EXAM_GUIDE.md](PROJECT_EXAM_GUIDE.md) as the main exam explanation and demo guide.

## Current Setup

| Item | Value |
| --- | --- |
| Java | 21 target, verified with JDK 25 |
| Framework | Spring Boot 3.5.x |
| Database | MySQL 8 |
| Database name | `utility_billing_db` |
| DB username | `root` |
| DB password | `root` |
| API docs | `http://localhost:8080/swagger-ui.html` |

## Main Features

- JWT signup and login.
- Role-based access for Admin, Operator, Finance, and Customer.
- Customer registration and approval.
- Customer and meter management.
- Monthly meter reading capture.
- Automatic bill generation through a MySQL trigger.
- Tariff, VAT, fixed service charge, and late penalty configuration.
- Bill approval by Admin/Finance.
- Partial and full customer payments.
- Payment approval and balance update.
- Stored notifications and SMTP email attempts.
- MySQL trigger, stored procedure with cursor, and bill-details view.
- Swagger/OpenAPI documentation.
- Postman collection.

## Run

If Maven says `JAVA_HOME` is missing, set it in PowerShell:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

Start the app:

```powershell
mvn spring-boot:run
```

Open Swagger:

```text
http://localhost:8080/swagger-ui.html
```

## Reset And Seed MySQL

```powershell
.\scripts\reset_mysql_db.ps1
$env:JAVA_HOME='C:\Program Files\Java\jdk-25.0.2'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn test
cmd /c "mysql -uroot -proot utility_billing_db < scripts\mysql_seed_demo.sql"
```

## Seeded Users

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@utility.rw` | `ICEman123` |
| Finance | `finance@utility.rw` | `ICEman123` |
| Operator | `operator@utility.rw` | `ICEman123` |
| Customer | `customer@utility.rw` | `ICEman123` |

## SMTP

To send real emails, set:

```powershell
$env:SMTP_EMAIL='your_email@gmail.com'
$env:SMTP_APP_PASSWORD='your gmail app password'
```

Without these values, the app still stores notifications in MySQL, but email sending will fail silently and continue.

## Assessment Note

The backend is mostly complete for the question paper. The only important limitation is tier-based tariff calculation: `TIER_BASED` exists as a tariff type, but current billing uses the flat-rate formula. Present this version as the flat tariff implementation.
