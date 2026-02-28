@echo off
REM MySQL Connection Test Script for RiskGuard Risk Service

echo ======================================
echo MySQL Connection Test
echo ======================================
echo.

echo Testing MySQL connection with different passwords...
echo.

REM Test 1: Empty password
echo [Test 1] Testing with EMPTY password...
mysql -u root -e "SELECT 'SUCCESS' as Result;" 2>nul
if %errorlevel% == 0 (
    echo [SUCCESS] Empty password works!
    echo Update application.properties: spring.datasource.password=
    goto :end
)

REM Test 2: Password "root"
echo [Test 2] Testing with password: root
mysql -u root -proot -e "SELECT 'SUCCESS' as Result;" 2>nul
if %errorlevel% == 0 (
    echo [SUCCESS] Password 'root' works!
    echo Update application.properties: spring.datasource.password=root
    goto :end
)

REM Test 3: Password "password"
echo [Test 3] Testing with password: password
mysql -u root -ppassword -e "SELECT 'SUCCESS' as Result;" 2>nul
if %errorlevel% == 0 (
    echo [SUCCESS] Password 'password' works!
    echo Update application.properties: spring.datasource.password=password
    goto :end
)

REM Test 4: Password "admin"
echo [Test 4] Testing with password: admin
mysql -u root -padmin -e "SELECT 'SUCCESS' as Result;" 2>nul
if %errorlevel% == 0 (
    echo [SUCCESS] Password 'admin' works!
    echo Update application.properties: spring.datasource.password=admin
    goto :end
)

REM Test 5: Password "mysql"
echo [Test 5] Testing with password: mysql
mysql -u root -pmysql -e "SELECT 'SUCCESS' as Result;" 2>nul
if %errorlevel% == 0 (
    echo [SUCCESS] Password 'mysql' works!
    echo Update application.properties: spring.datasource.password=mysql
    goto :end
)

echo.
echo [FAILED] None of the common passwords worked.
echo.
echo Please do ONE of the following:
echo 1. Find your MySQL password and update application.properties manually
echo 2. Create a new MySQL user (recommended - see README_MYSQL_SETUP.md)
echo 3. Reset your MySQL root password
echo.

:end
pause

