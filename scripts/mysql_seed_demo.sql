USE utility_billing_db;

INSERT INTO roles (deleted, name) VALUES
    (FALSE, 'ROLE_ADMIN'),
    (FALSE, 'ROLE_OPERATOR'),
    (FALSE, 'ROLE_FINANCE'),
    (FALSE, 'ROLE_CUSTOMER')
ON DUPLICATE KEY UPDATE deleted = VALUES(deleted);

SET @role_admin = (SELECT id FROM roles WHERE name = 'ROLE_ADMIN');
SET @role_operator = (SELECT id FROM roles WHERE name = 'ROLE_OPERATOR');
SET @role_finance = (SELECT id FROM roles WHERE name = 'ROLE_FINANCE');
SET @role_customer = (SELECT id FROM roles WHERE name = 'ROLE_CUSTOMER');

-- Demo login users. Customer users also have matching rows in customers.
INSERT INTO users (deleted, email, full_names, password, phone_number, status, role_id) VALUES
    (FALSE, 'admin@utility.rw', 'System Admin', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123456', 'ACTIVE', @role_admin),
    (FALSE, 'finance@utility.rw', 'Finance Officer', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123457', 'ACTIVE', @role_finance),
    (FALSE, 'operator@utility.rw', 'Meter Operator', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123458', 'ACTIVE', @role_operator),
    (FALSE, 'customer@utility.rw', 'Demo Customer', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123459', 'ACTIVE', @role_customer),
    (FALSE, 'rutayisiregael2000@gmail.com', 'Uwimana Chantal', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123460', 'ACTIVE', @role_customer),
    (FALSE, 'jean.customer@example.com', 'Niyonsenga Jean', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123461', 'ACTIVE', @role_customer),
    (FALSE, 'pending.customer@example.com', 'Mukamana Alice', '$2a$12$UJZln7S1c5XjyyJxHKO9QuD3zlTx6LCNPsJuJFrB32hAIK.9zGKM6', '+250788123462', 'INACTIVE', @role_customer)
ON DUPLICATE KEY UPDATE
    full_names = VALUES(full_names),
    password = VALUES(password),
    phone_number = VALUES(phone_number),
    status = VALUES(status),
    role_id = VALUES(role_id),
    deleted = FALSE;

INSERT INTO customers (deleted, address, email, full_names, national_id, phone_number, status) VALUES
    (FALSE, 'Kigali, Gasabo, Kimironko', 'customer@utility.rw', 'Demo Customer', '1199780012345678', '+250788123459', 'ACTIVE'),
    (FALSE, 'Kigali, Nyarugenge, Nyamirambo', 'rutayisiregael2000@gmail.com', 'Uwimana Chantal', '1199780012345679', '+250788123460', 'ACTIVE'),
    (FALSE, 'Musanze, Muhoza, Cyabararika', 'jean.customer@example.com', 'Niyonsenga Jean', '1199780012345680', '+250788123461', 'ACTIVE'),
    (FALSE, 'Huye, Tumba, Rango', 'pending.customer@example.com', 'Mukamana Alice', '1199780012345681', '+250788123462', 'INACTIVE')
ON DUPLICATE KEY UPDATE
    address = VALUES(address),
    full_names = VALUES(full_names),
    phone_number = VALUES(phone_number),
    status = VALUES(status),
    deleted = FALSE;

SET @customer_demo_id = (SELECT id FROM customers WHERE email = 'customer@utility.rw');
SET @customer_chantal_id = (SELECT id FROM customers WHERE email = 'rutayisiregael2000@gmail.com');
SET @customer_jean_id = (SELECT id FROM customers WHERE email = 'jean.customer@example.com');
SET @customer_pending_id = (SELECT id FROM customers WHERE email = 'pending.customer@example.com');

SET @old_tariff_version_index = (
    SELECT index_name
      FROM information_schema.statistics
     WHERE table_schema = DATABASE()
       AND table_name = 'tariff_versions'
       AND non_unique = 0
     GROUP BY index_name
    HAVING COUNT(*) = 1
       AND SUM(CASE WHEN column_name = 'version_number' THEN 1 ELSE 0 END) = 1
     LIMIT 1
);
SET @drop_old_tariff_version_index = IF(
    @old_tariff_version_index IS NULL,
    'SELECT 1',
    CONCAT('ALTER TABLE tariff_versions DROP INDEX `', @old_tariff_version_index, '`')
);
PREPARE drop_old_tariff_version_index_stmt FROM @drop_old_tariff_version_index;
EXECUTE drop_old_tariff_version_index_stmt;
DEALLOCATE PREPARE drop_old_tariff_version_index_stmt;

DELETE FROM tariff_versions
 WHERE version_number NOT IN (1, 2, 3);

INSERT INTO meters (deleted, installation_date, meter_number, meter_type, status, customer_id) VALUES
    (FALSE, '2026-01-10', 'MTR-WTR-0001', 'WATER', 'ACTIVE', @customer_demo_id),
    (FALSE, '2026-01-12', 'MTR-ELC-0001', 'ELECTRICITY', 'ACTIVE', @customer_demo_id),
    (FALSE, '2026-02-08', 'MTR-WTR-0002', 'WATER', 'ACTIVE', @customer_chantal_id),
    (FALSE, '2026-02-09', 'MTR-ELC-0002', 'ELECTRICITY', 'ACTIVE', @customer_chantal_id),
    (FALSE, '2026-03-03', 'MTR-WTR-0003', 'WATER', 'ACTIVE', @customer_jean_id),
    (FALSE, '2026-03-04', 'MTR-ELC-0003', 'ELECTRICITY', 'ACTIVE', @customer_jean_id)
ON DUPLICATE KEY UPDATE
    installation_date = VALUES(installation_date),
    meter_type = VALUES(meter_type),
    status = VALUES(status),
    customer_id = VALUES(customer_id),
    deleted = FALSE;

-- More tariff history. The current trigger uses the latest effective row for a meter type.
INSERT INTO tariff_versions (
    deleted,
    effective_from,
    fixed_service_charge,
    late_penalty_percent,
    meter_type,
    payment_due_days,
    tariff_type,
    unit_price,
    vat_percent,
    version_number
) VALUES
    (FALSE, '2026-01-01', 1000.00, 5.00, 'WATER', 15, 'FLAT', 75.00, 18.00, 1),
    (FALSE, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 1100.00, 5.00, 'WATER', 15, 'FLAT', 82.00, 18.00, 2),
    (FALSE, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 1200.00, 6.00, 'WATER', 20, 'TIER_BASED', 90.00, 18.00, 3),
    (FALSE, '2026-01-01', 1500.00, 7.50, 'ELECTRICITY', 10, 'FLAT', 125.00, 18.00, 1),
    (FALSE, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 1750.00, 7.50, 'ELECTRICITY', 12, 'FLAT', 135.00, 18.00, 2),
    (FALSE, DATE_ADD(CURDATE(), INTERVAL 30 DAY), 1900.00, 8.00, 'ELECTRICITY', 15, 'TIER_BASED', 150.00, 18.00, 3)
ON DUPLICATE KEY UPDATE
    effective_from = VALUES(effective_from),
    fixed_service_charge = VALUES(fixed_service_charge),
    late_penalty_percent = VALUES(late_penalty_percent),
    payment_due_days = VALUES(payment_due_days),
    tariff_type = VALUES(tariff_type),
    unit_price = VALUES(unit_price),
    vat_percent = VALUES(vat_percent),
    deleted = FALSE;

SET @reading_month = MONTH(CURDATE());
SET @reading_year = YEAR(CURDATE());
SET @demo_water_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-WTR-0001');
SET @demo_electric_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-ELC-0001');
SET @chantal_water_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-WTR-0002');
SET @chantal_electric_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-ELC-0002');
SET @jean_water_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-WTR-0003');
SET @jean_electric_meter_id = (SELECT id FROM meters WHERE meter_number = 'MTR-ELC-0003');

-- Rebuild the seeded current-month readings/bills so reruns fix stale or partial demo data.
DELETE FROM notifications
 WHERE bill_id IN (
     SELECT id FROM bills
      WHERE meter_id IN (@demo_water_meter_id, @demo_electric_meter_id, @chantal_water_meter_id, @chantal_electric_meter_id, @jean_water_meter_id, @jean_electric_meter_id)
        AND billing_month = @reading_month
        AND billing_year = @reading_year
 );

DELETE FROM payments
 WHERE bill_id IN (
     SELECT id FROM bills
      WHERE meter_id IN (@demo_water_meter_id, @demo_electric_meter_id, @chantal_water_meter_id, @chantal_electric_meter_id, @jean_water_meter_id, @jean_electric_meter_id)
        AND billing_month = @reading_month
        AND billing_year = @reading_year
 );

DELETE FROM bills
 WHERE meter_id IN (@demo_water_meter_id, @demo_electric_meter_id, @chantal_water_meter_id, @chantal_electric_meter_id, @jean_water_meter_id, @jean_electric_meter_id)
   AND billing_month = @reading_month
   AND billing_year = @reading_year;

DELETE FROM meter_readings
 WHERE meter_id IN (@demo_water_meter_id, @demo_electric_meter_id, @chantal_water_meter_id, @chantal_electric_meter_id, @jean_water_meter_id, @jean_electric_meter_id)
   AND reading_month = @reading_month
   AND reading_year = @reading_year;

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 150.00, 100.00, CURDATE(), @reading_month, @reading_year, @demo_water_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @demo_water_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 320.00, 200.00, CURDATE(), @reading_month, @reading_year, @demo_electric_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @demo_electric_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 95.00, 40.00, CURDATE(), @reading_month, @reading_year, @chantal_water_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @chantal_water_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 410.00, 280.00, CURDATE(), @reading_month, @reading_year, @chantal_electric_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @chantal_electric_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 72.00, 15.00, CURDATE(), @reading_month, @reading_year, @jean_water_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @jean_water_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

INSERT INTO meter_readings (deleted, current_reading, previous_reading, reading_date, reading_month, reading_year, meter_id)
SELECT FALSE, 510.00, 360.00, CURDATE(), @reading_month, @reading_year, @jean_electric_meter_id
WHERE NOT EXISTS (SELECT 1 FROM meter_readings WHERE meter_id = @jean_electric_meter_id AND reading_month = @reading_month AND reading_year = @reading_year);

SET @demo_water_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-WTR-0001' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);
SET @demo_electric_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-ELC-0001' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);
SET @chantal_water_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-WTR-0002' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);
SET @chantal_electric_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-ELC-0002' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);
SET @jean_water_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-WTR-0003' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);
SET @jean_electric_bill_id = (
    SELECT b.id FROM bills b JOIN meters m ON m.id = b.meter_id
     WHERE m.meter_number = 'MTR-ELC-0003' AND b.billing_month = @reading_month AND b.billing_year = @reading_year
     ORDER BY b.id DESC LIMIT 1
);

-- Keep Chantal's water bill pending so the bill approval queue has data.
UPDATE bills
   SET status = 'APPROVED'
 WHERE id IN (@demo_water_bill_id, @demo_electric_bill_id, @chantal_electric_bill_id, @jean_water_bill_id, @jean_electric_bill_id)
   AND status = 'PENDING_APPROVAL';

INSERT INTO payments (
    deleted, amount_paid, bill_id, payment_date, payment_method, status,
    previous_outstanding_balance, remaining_outstanding_balance, total_paid_so_far,
    late_penalty_added, bill_status_after_payment, payment_outcome, message
)
SELECT FALSE, 3000.00, @demo_water_bill_id, NOW(6), 'MOBILE_MONEY', 'PENDING_APPROVAL',
       b.outstanding_balance, b.outstanding_balance, 0.00, 0.00, b.status,
       'PENDING_APPROVAL', 'Seeded partial payment waiting for finance/admin approval.'
  FROM bills b
 WHERE b.id = @demo_water_bill_id
   AND NOT EXISTS (
       SELECT 1 FROM payments p
        WHERE p.bill_id = @demo_water_bill_id
          AND p.amount_paid = 3000.00
          AND p.payment_method = 'MOBILE_MONEY'
   );

SET @demo_electric_payment_amount = (SELECT outstanding_balance FROM bills WHERE id = @demo_electric_bill_id);

INSERT INTO payments (
    deleted, amount_paid, bill_id, payment_date, payment_method, status,
    previous_outstanding_balance, remaining_outstanding_balance, total_paid_so_far,
    late_penalty_added, bill_status_after_payment, payment_outcome, message
)
SELECT FALSE, @demo_electric_payment_amount, @demo_electric_bill_id, NOW(6), 'BANK_TRANSFER', 'PENDING_APPROVAL',
       b.outstanding_balance, b.outstanding_balance, 0.00, 0.00, b.status,
       'PENDING_APPROVAL', 'Seeded full electricity payment waiting for approval.'
  FROM bills b
 WHERE b.id = @demo_electric_bill_id
   AND @demo_electric_payment_amount > 0
   AND NOT EXISTS (
       SELECT 1 FROM payments p
        WHERE p.bill_id = @demo_electric_bill_id
          AND p.payment_method = 'BANK_TRANSFER'
   );

SET @demo_electric_payment_id = (
    SELECT id FROM payments
     WHERE bill_id = @demo_electric_bill_id AND payment_method = 'BANK_TRANSFER'
     ORDER BY id DESC LIMIT 1
);
SET @demo_electric_previous_balance = (SELECT outstanding_balance FROM bills WHERE id = @demo_electric_bill_id);

UPDATE payments p
   SET p.status = 'APPROVED',
       p.reviewed_at = NOW(6),
       p.previous_outstanding_balance = @demo_electric_previous_balance,
       p.remaining_outstanding_balance = 0.00,
       p.total_paid_so_far = p.amount_paid,
       p.late_penalty_added = 0.00,
       p.bill_status_after_payment = 'PAID',
       p.payment_outcome = 'FULL_PAYMENT',
       p.message = 'Seeded full payment approved. Outstanding balance is now 0.00 FRW.'
 WHERE p.id = @demo_electric_payment_id
   AND p.status = 'PENDING_APPROVAL';

INSERT INTO payments (
    deleted, amount_paid, bill_id, payment_date, payment_method, status,
    previous_outstanding_balance, remaining_outstanding_balance, total_paid_so_far,
    late_penalty_added, bill_status_after_payment, payment_outcome, message
)
SELECT FALSE, 2500.00, @chantal_electric_bill_id, NOW(6), 'CARD', 'PENDING_APPROVAL',
       b.outstanding_balance, b.outstanding_balance, 0.00, 0.00, b.status,
       'PENDING_APPROVAL', 'Seeded card payment rejected for demo review.'
  FROM bills b
 WHERE b.id = @chantal_electric_bill_id
   AND NOT EXISTS (
       SELECT 1 FROM payments p
        WHERE p.bill_id = @chantal_electric_bill_id
          AND p.amount_paid = 2500.00
          AND p.payment_method = 'CARD'
   );

SET @chantal_rejected_payment_id = (
    SELECT id FROM payments
     WHERE bill_id = @chantal_electric_bill_id AND amount_paid = 2500.00 AND payment_method = 'CARD'
     ORDER BY id DESC LIMIT 1
);

UPDATE payments p
   SET p.status = 'REJECTED',
       p.reviewed_at = NOW(6),
       p.rejection_reason = 'Seeded demo rejection: transaction reference could not be confirmed.',
       p.bill_status_after_payment = (SELECT status FROM bills WHERE id = @chantal_electric_bill_id),
       p.payment_outcome = 'REJECTED',
       p.message = 'Payment was rejected: transaction reference could not be confirmed.'
 WHERE p.id = @chantal_rejected_payment_id
   AND p.status = 'PENDING_APPROVAL';

INSERT INTO payments (
    deleted, amount_paid, bill_id, payment_date, payment_method, status,
    previous_outstanding_balance, remaining_outstanding_balance, total_paid_so_far,
    late_penalty_added, bill_status_after_payment, payment_outcome, message
)
SELECT FALSE, 2000.00, @jean_water_bill_id, NOW(6), 'CASH', 'PENDING_APPROVAL',
       b.outstanding_balance, b.outstanding_balance, 0.00, 0.00, b.status,
       'PENDING_APPROVAL', 'Seeded cash payment waiting for approval.'
  FROM bills b
 WHERE b.id = @jean_water_bill_id
   AND NOT EXISTS (
       SELECT 1 FROM payments p
        WHERE p.bill_id = @jean_water_bill_id
          AND p.amount_paid = 2000.00
          AND p.payment_method = 'CASH'
   );

SET @jean_cash_payment_id = (
    SELECT id FROM payments
     WHERE bill_id = @jean_water_bill_id AND amount_paid = 2000.00 AND payment_method = 'CASH'
     ORDER BY id DESC LIMIT 1
);
SET @jean_previous_balance = (SELECT outstanding_balance FROM bills WHERE id = @jean_water_bill_id);

UPDATE payments p
   SET p.status = 'APPROVED',
       p.reviewed_at = NOW(6),
       p.previous_outstanding_balance = @jean_previous_balance,
       p.remaining_outstanding_balance = @jean_previous_balance - p.amount_paid,
       p.total_paid_so_far = p.amount_paid,
       p.late_penalty_added = 0.00,
       p.bill_status_after_payment = 'PARTIALLY_PAID',
       p.payment_outcome = 'PARTIAL_PAYMENT',
       p.message = CONCAT('Seeded partial payment approved. Remaining outstanding balance is ', @jean_previous_balance - p.amount_paid, ' FRW.')
 WHERE p.id = @jean_cash_payment_id
   AND p.status = 'PENDING_APPROVAL';

SELECT 'Seed complete' AS status;
SELECT u.email, u.full_names, u.status, r.name AS role_name
  FROM users u
  JOIN roles r ON r.id = u.role_id
 ORDER BY u.id;
SELECT c.id AS customer_id, c.email, c.full_names, c.national_id, c.status AS customer_status, u.status AS login_status
  FROM customers c
  LEFT JOIN users u ON u.email = c.email
 ORDER BY c.id;
SELECT bill_reference, customer_name, meter_number, meter_type, total_amount, outstanding_balance, status
  FROM vw_bill_details
 ORDER BY generated_at DESC;
