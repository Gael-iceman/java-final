#!/usr/bin/env bash
set -euo pipefail

DB_NAME="${DB_NAME:-utility_billing_db}"
DB_USER="${DB_USER:-root}"
DB_PASSWORD="${DB_PASSWORD:-root}"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-3306}"

echo "Recreating MySQL database ${DB_NAME}..."
mysql -h "${DB_HOST}" -P "${DB_PORT}" -u "${DB_USER}" "-p${DB_PASSWORD}" <<SQL
DROP DATABASE IF EXISTS ${DB_NAME};
CREATE DATABASE ${DB_NAME} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
SQL

echo "Running Spring context once so Hibernate creates tables and schema.sql creates routines..."
mvn test

echo "Seeding demo data..."
mysql -h "${DB_HOST}" -P "${DB_PORT}" -u "${DB_USER}" "-p${DB_PASSWORD}" "${DB_NAME}" < scripts/mysql_seed_demo.sql

echo "Done."
echo "Start the app with: mvn spring-boot:run"
echo "Swagger: http://localhost:8080/swagger-ui.html"
