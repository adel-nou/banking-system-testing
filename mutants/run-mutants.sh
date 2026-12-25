#!/bin/bash
# Run from the project root (the folder with pom.xml).
ORIG=src/main/java/banking/Account.java
cp $ORIG /tmp/Account.bak
for m in M1 M2 M3 M4 M5 M6 M7 M8 M9 M10 T1 T2 T3 T4 T5 T6 T7; do
  cp mutants/$m/Account.java $ORIG
  out=$(mvn -q clean test -Dtest=banking.AccountTest,banking.AccountTransferTest 2>&1); code=$?
  if echo "$out" | grep -q "COMPILATION ERROR"; then res="COMPILE ERROR"
  elif [ $code -ne 0 ]; then res="KILLED"; else res="SURVIVED"; fi
  tests=$(echo "$out" | grep -oE 'banking\.[A-Za-z]+\.(tc|tr)[0-9]{2}[A-Za-z_]*' | sed 's/.*\.//' | sort -u | tr '\n' ' ')
  printf "%-4s %-14s %s\n" "$m" "$res" "$tests"
done
cp /tmp/Account.bak $ORIG
echo "Original Account.java restored."