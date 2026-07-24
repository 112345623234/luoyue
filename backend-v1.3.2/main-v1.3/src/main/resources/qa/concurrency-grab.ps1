param(
  [string]$BaseUrl = "http://localhost:9046/api/v1"
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
  param(
    [string]$Method,
    [string]$Path,
    [hashtable]$Headers,
    [object]$Body,
    [switch]$AllowFailure
  )

  $params = @{
    Method = $Method
    Uri = "$BaseUrl$Path"
    Headers = $Headers
    ContentType = "application/json"
  }
  if ($null -ne $Body) {
    $params.Body = ($Body | ConvertTo-Json -Depth 8)
  }

  try {
    return Invoke-RestMethod @params
  } catch {
    if ($AllowFailure -and $_.Exception.Response) {
      $sr = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
      return @{ status = [int]$_.Exception.Response.StatusCode.value__; body = $sr.ReadToEnd() }
    }
    throw
  }
}

function Ensure-Login {
  param(
    [string]$Account,
    [string]$Role,
    [string]$Terminal
  )

  try {
    Invoke-Api -Method POST -Path "/auth/register" -Headers @{} -Body @{
      account = $Account
      password = "Password1"
      role = $Role
      terminal = $Terminal
    } -AllowFailure | Out-Null
  } catch {
  }

  return Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
    account = $Account
    password = "Password1"
    terminal = $Terminal
  }
}

$suffix = Get-Date -Format "MMddHHmmss"
$studentAccount = "student_cc_" + $suffix
$runner1Account = "runner_cc_1_" + $suffix
$runner2Account = "runner_cc_2_" + $suffix

Write-Host "[1/6] login accounts"
$student = Ensure-Login -Account $studentAccount -Role "STUDENT" -Terminal "H5"
$r1 = Ensure-Login -Account $runner1Account -Role "RUNNER" -Terminal "MINI_PROGRAM"
$r2 = Ensure-Login -Account $runner2Account -Role "RUNNER" -Terminal "MINI_PROGRAM"
$super = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = "superadmin"
  password = "Password1"
  terminal = "ADMIN"
}

Write-Host "[2/6] create and login temp admin"
$adminAccount = "admin_cc_" + $suffix
Invoke-Api -Method POST -Path "/super-admin/admins" -Headers @{
  Authorization = "Bearer $($super.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  account = $adminAccount
  password = "Password1"
} | Out-Null
$admin = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = $adminAccount
  password = "Password1"
  terminal = "ADMIN"
}

Write-Host "[3/6] submit and approve runner applications"
$apply1 = Invoke-Api -Method POST -Path "/runners/apply" -Headers @{
  Authorization = "Bearer $($r1.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{ applyReason = "cc runner1" }
$apply2 = Invoke-Api -Method POST -Path "/runners/apply" -Headers @{
  Authorization = "Bearer $($r2.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{ applyReason = "cc runner2" }

Invoke-Api -Method POST -Path "/admin/runner-applications/$($apply1.data.id)/approve" -Headers @{
  Authorization = "Bearer $($admin.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{ reviewReason = "cc approve 1" } | Out-Null

Invoke-Api -Method POST -Path "/admin/runner-applications/$($apply2.data.id)/approve" -Headers @{
  Authorization = "Bearer $($admin.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{ reviewReason = "cc approve 2" } | Out-Null

Write-Host "[4/6] create open task"
$created = Invoke-Api -Method POST -Path "/tasks" -Headers @{
  Authorization = "Bearer $($student.data.token)"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  title = "cc-task"
  description = "concurrency-check"
  pickupAddress = "library"
  deliveryAddress = "dorm"
  pickupLatitude = 22.5420
  pickupLongitude = 114.0570
  deliveryLatitude = 22.5440
  deliveryLongitude = 114.0590
  rewardAmountFen = 500
  acceptTimeoutMinutes = 30
  expectFinishAt = (Get-Date).AddHours(4).ToString("yyyy-MM-ddTHH:mm:ss")
}
$taskId = $created.data.taskId

Write-Host "[5/6] concurrent grab"

$j1 = Start-Job -ScriptBlock {
  param($BaseUrl, $token, $taskId)
  try {
    Invoke-RestMethod -Method POST -Uri "$BaseUrl/tasks/$taskId/grab" -Headers @{
      Authorization = "Bearer $token"
      "Idempotency-Key" = [guid]::NewGuid().ToString()
    } -ContentType "application/json"
  } catch {
    if ($_.Exception.Response) {
      $sr = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
      $raw = $sr.ReadToEnd()
      return ($raw | ConvertFrom-Json)
    }
    throw
  }
} -ArgumentList $BaseUrl, $r1.data.token, $taskId

$j2 = Start-Job -ScriptBlock {
  param($BaseUrl, $token, $taskId)
  try {
    Invoke-RestMethod -Method POST -Uri "$BaseUrl/tasks/$taskId/grab" -Headers @{
      Authorization = "Bearer $token"
      "Idempotency-Key" = [guid]::NewGuid().ToString()
    } -ContentType "application/json"
  } catch {
    if ($_.Exception.Response) {
      $sr = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
      $raw = $sr.ReadToEnd()
      return ($raw | ConvertFrom-Json)
    }
    throw
  }
} -ArgumentList $BaseUrl, $r2.data.token, $taskId

Wait-Job $j1, $j2 | Out-Null
$result1 = Receive-Job $j1
$result2 = Receive-Job $j2

Write-Host "[6/6] results"
$combined = @($result1, $result2)
$combined | ConvertTo-Json -Depth 6

$codes = @($combined | ForEach-Object { [int]$_.code })
$hasOneSuccess = (($codes | Where-Object { $_ -eq 0 }).Count -eq 1)
$hasOneConflict = (($codes | Where-Object { $_ -in @(40910, 40911) }).Count -eq 1)
if ($hasOneSuccess -and $hasOneConflict) {
  Write-Host "Concurrency check passed." -ForegroundColor Green
} else {
  Write-Error "Concurrency check failed: expected one success and one conflict (40910/40911)."
}
