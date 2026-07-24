param(
  [string]$BaseUrl = "http://localhost:9046/api/v1"
)

$ErrorActionPreference = "Stop"

function New-IdemKey {
  return [guid]::NewGuid().ToString()
}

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
    $params.Body = ($Body | ConvertTo-Json -Depth 10)
  }

  try {
    return Invoke-RestMethod @params
  } catch {
    if ($AllowFailure) {
      if ($_.Exception.Response) {
        $reader = New-Object System.IO.StreamReader($_.Exception.Response.GetResponseStream())
        $raw = $reader.ReadToEnd()
        return @{ error = $raw; status = [int]$_.Exception.Response.StatusCode.value__ }
      }
      return @{ error = $_.Exception.Message; status = -1 }
    }
    throw
  }
}

function Ensure-Login {
  param(
    [string]$Account,
    [string]$Password,
    [string]$Role,
    [string]$Terminal
  )

  $reg = Invoke-Api -Method POST -Path "/auth/register" -Headers @{} -Body @{
    account = $Account
    password = $Password
    role = $Role
    terminal = $Terminal
  } -AllowFailure

  $login = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
    account = $Account
    password = $Password
    terminal = $Terminal
  }

  return $login.data.token
}

Write-Host "[A1] student register/login"
$suffix = Get-Date -Format "MMddHHmmss"
$student = "student_api_" + $suffix
$studentToken = Ensure-Login -Account $student -Password "Password1" -Role "STUDENT" -Terminal "H5"

Write-Host "[A2] runner register/login"
$runner = "runner_api_" + $suffix
$runnerToken = Ensure-Login -Account $runner -Password "Password1" -Role "RUNNER" -Terminal "MINI_PROGRAM"

Write-Host "[A3] superadmin login"
$superLogin = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = "superadmin"
  password = "Password1"
  terminal = "ADMIN"
}
$superToken = $superLogin.data.token

Write-Host "[A4] create admin"
$adminAccount = "admin_api_" + (Get-Date -Format "HHmmss")
$createAdmin = Invoke-Api -Method POST -Path "/super-admin/admins" -Headers @{
  Authorization = "Bearer $superToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{
  account = $adminAccount
  password = "Password1"
}
$adminId = $createAdmin.data.id

Write-Host "[A5] admin login"
$adminLogin = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = $adminAccount
  password = "Password1"
  terminal = "ADMIN"
}
$adminToken = $adminLogin.data.token

Write-Host "[A6] update runner profile"
Invoke-Api -Method POST -Path "/runners/profile" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{
  latitude = 22.5431
  longitude = 114.0579
  reputationScore = 88
} | Out-Null

Write-Host "[A7] runner apply"
$applyResp = Invoke-Api -Method POST -Path "/runners/apply" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{
  applyReason = "runner apply for qa"
}
$applicationId = $applyResp.data.id

Write-Host "[A8] get own application"
Invoke-Api -Method GET -Path "/runners/apply/$applicationId" -Headers @{ Authorization = "Bearer $runnerToken" } -Body $null | Out-Null

Write-Host "[A9] admin list pending applications"
$pending = Invoke-Api -Method GET -Path "/admin/runner-applications?limit=50" -Headers @{ Authorization = "Bearer $adminToken" } -Body $null
$pendingId = $pending.data[0].id
if ($pendingId) { $applicationId = $pendingId }

Write-Host "[A10] admin approve application"
Invoke-Api -Method POST -Path "/admin/runner-applications/$applicationId/approve" -Headers @{
  Authorization = "Bearer $adminToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{ reviewReason = "approved by api test" } | Out-Null

Write-Host "[A10b] runner2 apply then admin reject"
$runner2 = "runner_api2_" + $suffix
$runner2Token = Ensure-Login -Account $runner2 -Password "Password1" -Role "RUNNER" -Terminal "MINI_PROGRAM"
$applyResp2 = Invoke-Api -Method POST -Path "/runners/apply" -Headers @{
  Authorization = "Bearer $runner2Token"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{
  applyReason = "runner2 apply for reject path"
}
$applicationId2 = $applyResp2.data.id
Invoke-Api -Method POST -Path "/admin/runner-applications/$applicationId2/reject" -Headers @{
  Authorization = "Bearer $adminToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{ reviewReason = "rejected by api test" } | Out-Null

Write-Host "[A11] create task"
$task = Invoke-Api -Method POST -Path "/tasks" -Headers @{
  Authorization = "Bearer $studentToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body @{
  title = "api-full-task"
  description = "full-api-test"
  pickupAddress = "library-gate"
  deliveryAddress = "dorm-a"
  pickupLatitude = 22.5420
  pickupLongitude = 114.0570
  deliveryLatitude = 22.5440
  deliveryLongitude = 114.0590
  rewardAmountFen = 500
  acceptTimeoutMinutes = 30
  expectFinishAt = (Get-Date).AddHours(4).ToString("yyyy-MM-ddTHH:mm:ss")
}
$taskId = $task.data.taskId

Write-Host "[A12] list open tasks"
Invoke-Api -Method GET -Path "/tasks/open?pageNo=1&pageSize=20" -Headers @{ Authorization = "Bearer $runnerToken" } -Body $null | Out-Null

Write-Host "[A13] task detail"
Invoke-Api -Method GET -Path "/tasks/$taskId" -Headers @{ Authorization = "Bearer $runnerToken" } -Body $null | Out-Null

Write-Host "[A14] grab task"
Invoke-Api -Method POST -Path "/tasks/$taskId/grab" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body $null | Out-Null

Write-Host "[A15] complete task"
Invoke-Api -Method POST -Path "/tasks/$taskId/complete" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body $null | Out-Null

Write-Host "[A16] admin query orders"
Invoke-Api -Method GET -Path "/admin/orders?pageNo=1&pageSize=20" -Headers @{ Authorization = "Bearer $adminToken" } -Body $null | Out-Null

Write-Host "[A17] admin query users"
Invoke-Api -Method GET -Path "/admin/users?pageNo=1&pageSize=20" -Headers @{ Authorization = "Bearer $adminToken" } -Body $null | Out-Null

Write-Host "[A18] superadmin disable admin"
Invoke-Api -Method POST -Path "/super-admin/admins/$adminId/disable" -Headers @{
  Authorization = "Bearer $superToken"
  "Idempotency-Key" = (New-IdemKey)
} -Body $null | Out-Null

Write-Host "All 17 APIs have test code execution path in this script." -ForegroundColor Green
