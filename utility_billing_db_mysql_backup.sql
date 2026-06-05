-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: localhost    Database: utility_billing_db
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `bills`
--

DROP TABLE IF EXISTS `bills`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `bills` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `amount_before_tax` decimal(14,2) NOT NULL,
  `bill_reference` varchar(40) COLLATE utf8mb4_unicode_ci NOT NULL,
  `billing_month` int NOT NULL,
  `billing_year` int NOT NULL,
  `due_date` datetime(6) NOT NULL,
  `generated_at` datetime(6) NOT NULL,
  `outstanding_balance` decimal(14,2) NOT NULL,
  `penalty_amount` decimal(14,2) NOT NULL,
  `penalty_applied` bit(1) NOT NULL,
  `status` enum('APPROVED','OVERDUE','PAID','PARTIALLY_PAID','PENDING_APPROVAL','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `tax_amount` decimal(14,2) NOT NULL,
  `total_amount` decimal(14,2) NOT NULL,
  `customer_id` bigint NOT NULL,
  `meter_id` bigint NOT NULL,
  `reading_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2dw0v70ntv7lky5j1a93q4j5s` (`bill_reference`),
  KEY `FKoy9sc2dmxj2qwjeiiilf3yuxp` (`customer_id`),
  KEY `FKfes5685l6y4urtsc0cq3cobo1` (`meter_id`),
  KEY `FK1rtnpgvhs9hqthvu89tl36fe7` (`reading_id`),
  CONSTRAINT `FK1rtnpgvhs9hqthvu89tl36fe7` FOREIGN KEY (`reading_id`) REFERENCES `meter_readings` (`id`),
  CONSTRAINT `FKfes5685l6y4urtsc0cq3cobo1` FOREIGN KEY (`meter_id`) REFERENCES `meters` (`id`),
  CONSTRAINT `FKoy9sc2dmxj2qwjeiiilf3yuxp` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `bills`
--

LOCK TABLES `bills` WRITE;
/*!40000 ALTER TABLE `bills` DISABLE KEYS */;
INSERT INTO `bills` VALUES (1,_binary '\0',4750.00,'BILL-F846E4D1',6,2026,'2026-06-19 13:17:27.600618','2026-06-04 13:17:27.600618',2605.00,0.00,_binary '\0','PARTIALLY_PAID',855.00,5605.00,1,1,1),(2,_binary '\0',16500.00,'BILL-F848A603',6,2026,'2026-06-14 13:17:27.671607','2026-06-04 13:17:27.671607',0.00,0.00,_binary '\0','PAID',2970.00,19470.00,1,2,2);
/*!40000 ALTER TABLE `bills` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customers`
--

DROP TABLE IF EXISTS `customers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `address` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_names` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `national_id` varchar(16) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone_number` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('ACTIVE','INACTIVE') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKrfbvkrffamfql7cjmen8v976v` (`email`),
  UNIQUE KEY `UKe9mc7sqi5m0vi278e2h2tmioe` (`national_id`),
  UNIQUE KEY `UK6v6x92wb400iwh6unf5rwiim4` (`phone_number`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customers`
--

LOCK TABLES `customers` WRITE;
/*!40000 ALTER TABLE `customers` DISABLE KEYS */;
INSERT INTO `customers` VALUES (1,_binary '\0','Kigali, Gasabo, Kimironko','customer@utility.rw','Demo Customer','1199780012345678','+250788123459','ACTIVE');
/*!40000 ALTER TABLE `customers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `meter_readings`
--

DROP TABLE IF EXISTS `meter_readings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `meter_readings` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `current_reading` decimal(12,2) NOT NULL,
  `previous_reading` decimal(12,2) NOT NULL,
  `reading_date` date NOT NULL,
  `reading_month` int NOT NULL,
  `reading_year` int NOT NULL,
  `meter_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKsycsyd8ljohr2d6e9vj026l7d` (`meter_id`,`reading_month`,`reading_year`),
  CONSTRAINT `FKnalaulqjlf29g1dlukdeyg0g4` FOREIGN KEY (`meter_id`) REFERENCES `meters` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `meter_readings`
--

LOCK TABLES `meter_readings` WRITE;
/*!40000 ALTER TABLE `meter_readings` DISABLE KEYS */;
INSERT INTO `meter_readings` VALUES (1,_binary '\0',150.00,100.00,'2026-06-04',6,2026,1),(2,_binary '\0',320.00,200.00,'2026-06-04',6,2026,2);
/*!40000 ALTER TABLE `meter_readings` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_generate_bill_from_reading` AFTER INSERT ON `meter_readings` FOR EACH ROW BEGIN DECLARE v_customer_id BIGINT; DECLARE v_customer_name VARCHAR(120); DECLARE v_customer_status VARCHAR(20); DECLARE v_meter_type VARCHAR(20); DECLARE v_tariff_id BIGINT; DECLARE v_unit_price DECIMAL(12,2); DECLARE v_fixed_service_charge DECIMAL(12,2); DECLARE v_vat_percent DECIMAL(5,2); DECLARE v_late_penalty_percent DECIMAL(5,2); DECLARE v_payment_due_days INT; DECLARE v_units DECIMAL(14,2); DECLARE v_amount_before_tax DECIMAL(14,2); DECLARE v_tax_amount DECIMAL(14,2); DECLARE v_total_amount DECIMAL(14,2); DECLARE v_bill_id BIGINT; DECLARE v_bill_reference VARCHAR(40); DECLARE v_due_date DATETIME(6); DECLARE v_not_found BOOLEAN DEFAULT FALSE; DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_not_found = TRUE; SET v_not_found = FALSE; SELECT m.customer_id, m.meter_type, c.full_names, c.status INTO v_customer_id, v_meter_type, v_customer_name, v_customer_status FROM meters m JOIN customers c ON c.id = m.customer_id WHERE m.id = NEW.meter_id; IF v_not_found OR v_customer_id IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Meter or customer not found'; END IF; IF v_customer_status <> 'ACTIVE' THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Inactive customers cannot receive bills'; END IF; SET v_not_found = FALSE; SELECT tv.id, tv.unit_price, tv.fixed_service_charge, tv.vat_percent, tv.late_penalty_percent, tv.payment_due_days INTO v_tariff_id, v_unit_price, v_fixed_service_charge, v_vat_percent, v_late_penalty_percent, v_payment_due_days FROM tariff_versions tv WHERE tv.meter_type = v_meter_type AND tv.effective_from <= NEW.reading_date ORDER BY tv.effective_from DESC, tv.version_number DESC LIMIT 1; IF v_not_found OR v_tariff_id IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No applicable tariff found for meter type and reading date'; END IF; SET v_units = NEW.current_reading - NEW.previous_reading; IF v_units <= 0 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Current reading must be greater than previous reading'; END IF; SET v_amount_before_tax = ROUND((v_units * v_unit_price) + v_fixed_service_charge, 2); SET v_tax_amount = ROUND(v_amount_before_tax * v_vat_percent / 100, 2); SET v_total_amount = ROUND(v_amount_before_tax + v_tax_amount, 2); SET v_bill_reference = CONCAT('BILL-', UPPER(SUBSTRING(REPLACE(UUID(), '-', ''), 1, 8))); SET v_due_date = DATE_ADD(NOW(6), INTERVAL v_payment_due_days DAY); INSERT INTO bills ( amount_before_tax, bill_reference, billing_month, billing_year, customer_id, deleted, due_date, generated_at, meter_id, outstanding_balance, penalty_amount, penalty_applied, reading_id, status, tax_amount, total_amount ) VALUES ( v_amount_before_tax, v_bill_reference, NEW.reading_month, NEW.reading_year, v_customer_id, FALSE, v_due_date, NOW(6), NEW.meter_id, v_total_amount, 0.00, FALSE, NEW.id, 'PENDING_APPROVAL', v_tax_amount, v_total_amount ); SET v_bill_id = LAST_INSERT_ID(); INSERT INTO notifications (customer_id, bill_id, message, channel, created_at, sent, deleted) VALUES ( v_customer_id, v_bill_id, CONCAT('Dear ', COALESCE(v_customer_name, 'Customer'), ', Your ', NEW.reading_month, '/', NEW.reading_year, ' utility bill of ', v_total_amount, ' FRW has been successfully processed.'), 'EMAIL', NOW(6), FALSE, FALSE ); END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `meters`
--

DROP TABLE IF EXISTS `meters`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `meters` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `installation_date` date NOT NULL,
  `meter_number` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `meter_type` enum('ELECTRICITY','WATER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('ACTIVE','INACTIVE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKk56j5m520o5me94hml3y3u772` (`meter_number`),
  KEY `FKdgg79dhtsr0eumbce7ipw58lj` (`customer_id`),
  CONSTRAINT `FKdgg79dhtsr0eumbce7ipw58lj` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `meters`
--

LOCK TABLES `meters` WRITE;
/*!40000 ALTER TABLE `meters` DISABLE KEYS */;
INSERT INTO `meters` VALUES (1,_binary '\0','2026-01-10','MTR-WTR-0001','WATER','ACTIVE',1),(2,_binary '\0','2026-01-12','MTR-ELC-0001','ELECTRICITY','ACTIVE',1);
/*!40000 ALTER TABLE `meters` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `channel` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `message` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sent` bit(1) NOT NULL,
  `bill_id` bigint DEFAULT NULL,
  `customer_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK28wkse7ifkf33ani76n85rglf` (`bill_id`),
  KEY `FK30dp6ycner3dgso3scgc9vghy` (`customer_id`),
  CONSTRAINT `FK28wkse7ifkf33ani76n85rglf` FOREIGN KEY (`bill_id`) REFERENCES `bills` (`id`),
  CONSTRAINT `FK30dp6ycner3dgso3scgc9vghy` FOREIGN KEY (`customer_id`) REFERENCES `customers` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,_binary '\0','EMAIL','2026-06-04 13:17:27.600618','Dear Demo Customer, Your 6/2026 utility bill of 5605.00 FRW has been successfully processed.',_binary '\0',1,1),(2,_binary '\0','EMAIL','2026-06-04 13:17:27.671607','Dear Demo Customer, Your 6/2026 utility bill of 19470.00 FRW has been successfully processed.',_binary '\0',2,1),(3,_binary '\0','EMAIL','2026-06-04 13:18:07.324955','Dear Demo Customer, Your 6/2026 utility bill of 19470.00 FRW has been successfully processed.',_binary '\0',2,1);
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payments`
--

DROP TABLE IF EXISTS `payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payments` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `amount_paid` decimal(14,2) NOT NULL,
  `bill_status_after_payment` enum('APPROVED','OVERDUE','PAID','PARTIALLY_PAID','PENDING_APPROVAL','REJECTED') COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `late_penalty_added` decimal(14,2) NOT NULL,
  `message` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payment_date` datetime(6) NOT NULL,
  `payment_method` enum('BANK_TRANSFER','CARD','CASH','MOBILE_MONEY') COLLATE utf8mb4_unicode_ci NOT NULL,
  `payment_outcome` varchar(60) COLLATE utf8mb4_unicode_ci NOT NULL,
  `previous_outstanding_balance` decimal(14,2) NOT NULL,
  `rejection_reason` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `remaining_outstanding_balance` decimal(14,2) NOT NULL,
  `reviewed_at` datetime(6) DEFAULT NULL,
  `status` enum('APPROVED','PENDING_APPROVAL','REJECTED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_paid_so_far` decimal(14,2) NOT NULL,
  `bill_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK9565r6579khpdjxnyla0l2ycd` (`bill_id`),
  CONSTRAINT `FK9565r6579khpdjxnyla0l2ycd` FOREIGN KEY (`bill_id`) REFERENCES `bills` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payments`
--

LOCK TABLES `payments` WRITE;
/*!40000 ALTER TABLE `payments` DISABLE KEYS */;
INSERT INTO `payments` VALUES (1,_binary '\0',3000.00,'PARTIALLY_PAID',0.00,'Seeded partial payment approved. Remaining outstanding balance is 2605.000000000000000000000000000000 FRW.','2026-06-04 13:17:27.691503','MOBILE_MONEY','PARTIAL_PAYMENT',5605.00,NULL,2605.00,'2026-06-04 13:18:07.312003','APPROVED',3000.00,1),(2,_binary '\0',19470.00,'PAID',0.00,'Seeded full payment approved. Outstanding balance is now 0.00 FRW.','2026-06-04 13:18:07.319073','BANK_TRANSFER','FULL_PAYMENT',19470.00,NULL,0.00,'2026-06-04 13:18:07.324955','APPROVED',19470.00,2);
/*!40000 ALTER TABLE `payments` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`root`@`localhost`*/ /*!50003 TRIGGER `trg_process_payment` AFTER UPDATE ON `payments` FOR EACH ROW BEGIN DECLARE v_total_paid DECIMAL(14,2); DECLARE v_total_amount DECIMAL(14,2); DECLARE v_new_balance DECIMAL(14,2); DECLARE v_bill_status VARCHAR(30); DECLARE v_existing_status VARCHAR(30); DECLARE v_customer_id BIGINT; DECLARE v_customer_name VARCHAR(120); DECLARE v_billing_month INT; DECLARE v_billing_year INT; DECLARE v_due_date DATETIME(6); IF NEW.status = 'APPROVED' AND OLD.status <> 'APPROVED' THEN SELECT b.total_amount, b.customer_id, b.billing_month, b.billing_year, b.status, b.due_date INTO v_total_amount, v_customer_id, v_billing_month, v_billing_year, v_existing_status, v_due_date FROM bills b WHERE b.id = NEW.bill_id; SELECT COALESCE(SUM(p.amount_paid), 0.00) INTO v_total_paid FROM payments p WHERE p.bill_id = NEW.bill_id AND p.status = 'APPROVED'; SET v_new_balance = GREATEST(v_total_amount - v_total_paid, 0.00); IF v_new_balance = 0.00 THEN SET v_bill_status = 'PAID'; ELSEIF NOW(6) > v_due_date THEN SET v_bill_status = 'OVERDUE'; ELSEIF v_total_paid > 0.00 THEN SET v_bill_status = 'PARTIALLY_PAID'; ELSE SET v_bill_status = v_existing_status; END IF; UPDATE bills SET outstanding_balance = v_new_balance, status = v_bill_status WHERE id = NEW.bill_id; IF v_bill_status = 'PAID' THEN SELECT c.full_names INTO v_customer_name FROM customers c WHERE c.id = v_customer_id; INSERT INTO notifications (customer_id, bill_id, message, channel, created_at, sent, deleted) VALUES ( v_customer_id, NEW.bill_id, CONCAT('Dear ', COALESCE(v_customer_name, 'Customer'), ', Your ', v_billing_month, '/', v_billing_year, ' utility bill of ', v_total_amount, ' FRW has been successfully processed.'), 'EMAIL', NOW(6), FALSE, FALSE ); END IF; END IF; END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `name` enum('ROLE_ADMIN','ROLE_CUSTOMER','ROLE_FINANCE','ROLE_OPERATOR') COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKofx66keruapi6vyqpv6f2or37` (`name`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
INSERT INTO `roles` VALUES (1,_binary '\0','ROLE_ADMIN'),(2,_binary '\0','ROLE_OPERATOR'),(3,_binary '\0','ROLE_FINANCE'),(4,_binary '\0','ROLE_CUSTOMER');
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tariff_versions`
--

DROP TABLE IF EXISTS `tariff_versions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tariff_versions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `effective_from` date NOT NULL,
  `fixed_service_charge` decimal(12,2) NOT NULL,
  `late_penalty_percent` decimal(5,2) NOT NULL,
  `meter_type` enum('ELECTRICITY','WATER') COLLATE utf8mb4_unicode_ci NOT NULL,
  `payment_due_days` int NOT NULL,
  `tariff_type` enum('FLAT','TIER_BASED') COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `vat_percent` decimal(5,2) NOT NULL,
  `version_number` int NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKs2jbjgks8wsetbyb7th94609p` (`meter_type`,`version_number`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tariff_versions`
--

LOCK TABLES `tariff_versions` WRITE;
/*!40000 ALTER TABLE `tariff_versions` DISABLE KEYS */;
INSERT INTO `tariff_versions` VALUES (1,_binary '\0','2026-01-01',1000.00,5.00,'WATER',15,'FLAT',75.00,18.00,1),(2,_binary '\0','2026-01-01',1500.00,7.50,'ELECTRICITY',10,'FLAT',125.00,18.00,1);
/*!40000 ALTER TABLE `tariff_versions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `deleted` bit(1) NOT NULL,
  `email` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_names` varchar(120) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone_number` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` enum('ACTIVE','INACTIVE') COLLATE utf8mb4_unicode_ci NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`),
  UNIQUE KEY `UK9q63snka3mdh91as4io72espi` (`phone_number`),
  KEY `FKp56c1712k691lhsyewcssf40f` (`role_id`),
  CONSTRAINT `FKp56c1712k691lhsyewcssf40f` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,_binary '\0','admin@utility.rw','System Admin','$2a$10$ARPznJcyEIal3mdKOa8AV.VFGK9c5OT18qvFOWI/zriqjXH6E/v3K','+250788123456','ACTIVE',1),(2,_binary '\0','finance@utility.rw','Finance Officer','$2a$10$XndNsGk7q01h7HJKUge45uZAbYo8EgaqmUj8M4mY61G76yAHwjIoC','+250788123457','ACTIVE',3),(3,_binary '\0','operator@utility.rw','Meter Operator','$2a$10$a.DP7nNt76tcpRaHlIrwb.ax91clwvNRUgql1SGb.ze6P3CCGe59K','+250788123458','ACTIVE',2),(4,_binary '\0','customer@utility.rw','Demo Customer','$2a$10$fXoQSst3G8t2FwK78hu9XOkKkj7nKZIgxprx/C3s1xroDem3HeVDe','+250788123459','ACTIVE',4);
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `vw_bill_details`
--

DROP TABLE IF EXISTS `vw_bill_details`;
/*!50001 DROP VIEW IF EXISTS `vw_bill_details`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `vw_bill_details` AS SELECT 
 1 AS `bill_reference`,
 1 AS `customer_name`,
 1 AS `national_id`,
 1 AS `meter_number`,
 1 AS `meter_type`,
 1 AS `billing_month`,
 1 AS `billing_year`,
 1 AS `total_amount`,
 1 AS `outstanding_balance`,
 1 AS `status`,
 1 AS `generated_at`,
 1 AS `due_date`*/;
SET character_set_client = @saved_cs_client;

--
-- Dumping events for database 'utility_billing_db'
--

--
-- Dumping routines for database 'utility_billing_db'
--
/*!50003 DROP PROCEDURE IF EXISTS `sp_notify_fully_paid_bills` */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_notify_fully_paid_bills`()
BEGIN DECLARE done BOOLEAN DEFAULT FALSE; DECLARE v_bill_id BIGINT; DECLARE v_customer_id BIGINT; DECLARE v_full_names VARCHAR(120); DECLARE v_billing_month INT; DECLARE v_billing_year INT; DECLARE v_total_amount DECIMAL(14,2); DECLARE cur CURSOR FOR SELECT b.id AS bill_id, c.id AS customer_id, c.full_names, b.billing_month, b.billing_year, b.total_amount FROM bills b JOIN customers c ON c.id = b.customer_id WHERE b.status = 'PAID'; DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE; OPEN cur; read_loop: LOOP FETCH cur INTO v_bill_id, v_customer_id, v_full_names, v_billing_month, v_billing_year, v_total_amount; IF done THEN LEAVE read_loop; END IF; INSERT INTO notifications (customer_id, bill_id, message, channel, created_at, sent, deleted) VALUES ( v_customer_id, v_bill_id, CONCAT('Dear ', v_full_names, ', Your ', v_billing_month, '/', v_billing_year, ' utility bill of ', v_total_amount, ' FRW has been successfully processed.'), 'EMAIL', NOW(6), FALSE, FALSE ); END LOOP; CLOSE cur; END ;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Final view structure for view `vw_bill_details`
--

/*!50001 DROP VIEW IF EXISTS `vw_bill_details`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `vw_bill_details` AS select `b`.`bill_reference` AS `bill_reference`,`c`.`full_names` AS `customer_name`,`c`.`national_id` AS `national_id`,`m`.`meter_number` AS `meter_number`,`m`.`meter_type` AS `meter_type`,`b`.`billing_month` AS `billing_month`,`b`.`billing_year` AS `billing_year`,`b`.`total_amount` AS `total_amount`,`b`.`outstanding_balance` AS `outstanding_balance`,`b`.`status` AS `status`,`b`.`generated_at` AS `generated_at`,`b`.`due_date` AS `due_date` from ((`bills` `b` join `customers` `c` on((`c`.`id` = `b`.`customer_id`))) join `meters` `m` on((`m`.`id` = `b`.`meter_id`))) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-04 13:27:24
