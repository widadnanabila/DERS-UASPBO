#!/bin/sh
# Menjalankan 26 skenario uji logika bisnis (tidak membutuhkan database)
mkdir -p out
javac -d out $(find src -name '*.java') || exit 1
java -cp out ders.test.SkenarioUji
