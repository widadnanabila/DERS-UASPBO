#!/bin/sh
# Compile dan jalankan DERS (butuh JDK 11+ dan driver MariaDB di folder lib/)
mkdir -p out
javac -d out $(find src -name '*.java') || exit 1
java -cp "out:lib/*" ders.Main
