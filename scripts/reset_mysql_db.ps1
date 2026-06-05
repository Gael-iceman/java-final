param(
    [string]$DatabaseName = "utility_billing_db",
    [string]$User = "root",
    [string]$Password = "root",
    [string]$HostName = "localhost",
    [int]$Port = 3306
)

$ErrorActionPreference = "Stop"

mysql -h $HostName -P $Port -u $User "-p$Password" -e @"
DROP DATABASE IF EXISTS $DatabaseName;
CREATE DATABASE $DatabaseName CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
"@

Write-Host "MySQL database '$DatabaseName' was recreated."
Write-Host "Start the Spring Boot app once so Hibernate creates tables and schema.sql creates routines."
Write-Host "Then seed demo data with:"
Write-Host "mysql -h $HostName -P $Port -u $User -p$Password $DatabaseName < scripts/mysql_seed_demo.sql"
