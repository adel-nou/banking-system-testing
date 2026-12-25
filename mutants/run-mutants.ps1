# Run from the project root (the folder with pom.xml).
$orig = "src\main\java\banking\Account.java"
Copy-Item $orig "$env:TEMP\Account.bak" -Force
$names = "M1","M2","M3","M4","M5","M6","M7","M8","M9","M10","T1","T2","T3","T4","T5","T6","T7"
$rows = @()
foreach ($m in $names) {
  Copy-Item "mutants\$m\Account.java" $orig -Force
  Write-Host "Running $m ..."
  $out = mvn -q clean test "-Dtest=banking.AccountTest,banking.AccountTransferTest" 2>&1 | Out-String
  $code = $LASTEXITCODE
  if ($out -match "COMPILATION ERROR") { $res = "COMPILE ERROR" }
  elseif ($code -ne 0) { $res = "KILLED" }
  else { $res = "SURVIVED" }
  $tests = ([regex]::Matches($out, 'banking\.\w+\.((tc|tr)\d\d\w*)') | ForEach-Object { $_.Groups[1].Value } | Sort-Object -Unique) -join ", "
  $rows += [pscustomobject]@{ Mutant = $m; Result = $res; FailingTests = $tests }
}
Copy-Item "$env:TEMP\Account.bak" $orig -Force
$rows | Format-Table -AutoSize
Write-Host "Original Account.java restored."