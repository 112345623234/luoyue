param(
  [string]$DbHost = $(if ($env:ERRAND_DB_HOST) { $env:ERRAND_DB_HOST } else { "127.0.0.1" }),
  [int]$DbPort = $(if ($env:ERRAND_DB_PORT) { [int]$env:ERRAND_DB_PORT } else { 3306 }),
  [string]$DbName = $(if ($env:ERRAND_DB_NAME) { $env:ERRAND_DB_NAME } else { "nblg_apply" }),
  [string]$DbUser = $(if ($env:ERRAND_DB_USERNAME) { $env:ERRAND_DB_USERNAME } else { "root" }),
  [string]$DbPassword = $(if ($env:ERRAND_DB_PASSWORD) { $env:ERRAND_DB_PASSWORD } else { "" }),
  [string]$MysqlExe = $(if ($env:MYSQL_EXE) { $env:MYSQL_EXE } else { "" }),
  [string]$RedisHost = $(if ($env:ERRAND_REDIS_HOST) { $env:ERRAND_REDIS_HOST } else { "127.0.0.1" }),
  [int]$RedisPort = $(if ($env:ERRAND_REDIS_PORT) { [int]$env:ERRAND_REDIS_PORT } else { 6379 }),
  [string]$RabbitMqHost = $(if ($env:ERRAND_RABBITMQ_HOST) { $env:ERRAND_RABBITMQ_HOST } else { "127.0.0.1" }),
  [int]$RabbitMqPort = $(if ($env:ERRAND_RABBITMQ_PORT) { [int]$env:ERRAND_RABBITMQ_PORT } else { 5672 })
)

$ErrorActionPreference = "Stop"
$workspace = Split-Path -Parent (Split-Path -Parent (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)))
$sqlDir = Join-Path $workspace "src/main/resources/sql"

function Test-Dep([string]$name, [scriptblock]$action) {
  try {
    $result = & $action
    Write-Host "[OK] $name -> $result" -ForegroundColor Green
    return $true
  } catch {
    Write-Host "[FAIL] $name -> $($_.Exception.Message)" -ForegroundColor Red
    return $false
  }
}

Write-Host "[1/4] dependency checks"
if (-not $MysqlExe) {
  $candidates = @(
    "D:\Mysq\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "D:\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysql.exe"
  )
  foreach ($candidate in $candidates) {
    if (Test-Path $candidate) {
      $MysqlExe = $candidate
      break
    }
  }
}

if (-not $DbPassword) {
  throw "ERRAND_DB_PASSWORD environment variable is required. Set it before running this script."
}

$mysqlPort = Test-NetConnection -ComputerName $DbHost -Port $DbPort -WarningAction SilentlyContinue
if ($mysqlPort.TcpTestSucceeded) {
  Write-Host "[OK] MySQL TCP ${DbHost}:$DbPort reachable" -ForegroundColor Green
} else {
  Write-Host "[FAIL] MySQL TCP ${DbHost}:$DbPort unreachable" -ForegroundColor Red
  throw "MySQL is not reachable. Start MySQL and retry."
}

$null = Test-Dep "Redis PING" { (redis-cli -h $RedisHost -p $RedisPort ping) }
$null = Test-Dep "RabbitMQ TCP $RabbitMqPort" {
  $r = Test-NetConnection -ComputerName $RabbitMqHost -Port $RabbitMqPort -WarningAction SilentlyContinue
  if (-not $r.TcpTestSucceeded) { throw "RabbitMQ port $RabbitMqPort unreachable" }
  "reachable"
}

if (-not (Test-Path $MysqlExe)) {
  throw "mysql client not found. Set MYSQL_EXE or update the candidate paths in preflight-init.ps1."
}

Write-Host "[2/4] create database if not exists"
try {
  & $MysqlExe -h $DbHost -P $DbPort -u $DbUser -p$DbPassword -e "CREATE DATABASE IF NOT EXISTS $DbName DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
} catch {
  throw @"
Failed to create database using user '$DbUser' on ${DbHost}:${DbPort}.
Check DB credentials or set ERRAND_DB_USERNAME / ERRAND_DB_PASSWORD before running this script.
Original error: $($_.Exception.Message)
"@
}

Write-Host "[3/4] apply schema scripts"
$schemaScripts = @(
  "schema.sql",
  "seed.sql"
)

foreach ($script in $schemaScripts) {
  $full = Join-Path $sqlDir $script
  if (-not (Test-Path $full)) {
    throw "Missing SQL script: $full"
  }
  Write-Host "Applying $script"
  $mysqlPath = ($full -replace "\\", "/")
  & $MysqlExe -h $DbHost -P $DbPort -u $DbUser -p$DbPassword $DbName -e "SOURCE '$mysqlPath';"
}

Write-Host "[4/4] verify superadmin and seed users"
& $MysqlExe -h $DbHost -P $DbPort -u $DbUser -p$DbPassword $DbName -e "SELECT account, role, status FROM sys_user WHERE account IN ('superadmin','admin01','student01','runner01') ORDER BY account;"

Write-Host "Preflight initialization completed." -ForegroundColor Green
