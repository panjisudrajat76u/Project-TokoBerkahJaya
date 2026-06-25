#!/bin/bash
# ============================================================
#  BUILD & RUN — Toko Berkah Jaya (Linux/Mac)
#  Pastikan MySQL Connector JAR ada di folder lib/
# ============================================================

JAVA_SRC="src"
BIN="bin"
LIB="lib"
MAIN="berkahjaya.Main"
JAR_NAME="BerkahJaya.jar"
# Sesuaikan nama JAR MySQL Connector di bawah ini
MYSQL_JAR="$LIB/mysql-connector-j-8.x.x.jar"

mkdir -p $BIN

echo "========================================"
echo " Mengcompile source code..."
echo "========================================"

find $JAVA_SRC -name "*.java" > sources.txt

javac -cp "$MYSQL_JAR" \
      -d $BIN \
      @sources.txt

if [ $? -ne 0 ]; then
  echo "[ERROR] Kompilasi gagal!"
  rm sources.txt
  exit 1
fi

rm sources.txt

echo "========================================"
echo " Membuat JAR executable..."
echo "========================================"

echo "Main-Class: $MAIN" > manifest.txt
echo "Class-Path: $MYSQL_JAR" >> manifest.txt

jar cfm $JAR_NAME manifest.txt -C $BIN .
rm manifest.txt

echo "========================================"
echo " Menjalankan aplikasi..."
echo "========================================"

java -cp "$JAR_NAME:$MYSQL_JAR" $MAIN
