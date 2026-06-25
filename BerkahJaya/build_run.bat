@echo off
REM ============================================================
REM  BUILD & RUN — Toko Berkah Jaya
REM  Pastikan MySQL Connector JAR sudah ada di folder lib/
REM ============================================================

SET JAVA_SRC=src
SET BIN=bin
SET LIB=lib
SET MAIN=berkahjaya.Main
SET JAR_NAME=BerkahJaya.jar

REM Buat folder bin jika belum ada
if not exist %BIN% mkdir %BIN%

echo ========================================
echo  Mengcompile source code...
echo ========================================

REM Compile semua file .java
javac -cp "%LIB%\mysql-connector-j-8.x.x.jar" ^
      -d %BIN% ^
      -sourcepath %JAVA_SRC% ^
      %JAVA_SRC%\berkahjaya\Main.java ^
      %JAVA_SRC%\berkahjaya\util\*.java ^
      %JAVA_SRC%\berkahjaya\model\*.java ^
      %JAVA_SRC%\berkahjaya\dao\*.java ^
      %JAVA_SRC%\berkahjaya\ui\*.java

IF %ERRORLEVEL% NEQ 0 (
    echo [ERROR] Kompilasi gagal!
    pause
    exit /b 1
)

echo ========================================
echo  Membuat JAR executable...
echo ========================================

REM Buat MANIFEST
echo Main-Class: %MAIN% > manifest.txt
echo Class-Path: lib/mysql-connector-j-8.x.x.jar >> manifest.txt

jar cfm %JAR_NAME% manifest.txt -C %BIN% .
del manifest.txt

echo ========================================
echo  Menjalankan aplikasi...
echo ========================================

java -cp "%JAR_NAME%;%LIB%\mysql-connector-j-8.x.x.jar" %MAIN%

pause
