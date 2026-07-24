param(
  [string]$BaseUrl = "http://localhost:9046/api/v1",
  [string]$RunSuffix = (Get-Date -Format "HHmmss"),
  [switch]$StopOnError = $true
)

$ErrorActionPreference = "Stop"

function Invoke-Api {
  param(
    [string]$Method,
    [string]$Path,
    [hashtable]$Headers,
    [object]$Body
  )

  $params = @{
    Method      = $Method
    Uri         = "$BaseUrl$Path"
    Headers     = $Headers
    ContentType = "application/json"
  }
  if ($null -ne $Body) {
    $params.Body = ($Body | ConvertTo-Json -Depth 5)
  }

  return Invoke-RestMethod @params
}

function Ensure-Login {
  param(
    [string]$Account,
    [string]$Password,
    [string]$Role,
    [string]$Terminal
  )

  try {
    Invoke-Api -Method POST -Path "/auth/register" -Headers @{} -Body @{
      account = $Account
      password = $Password
      role = $Role
      terminal = $Terminal
    } | Out-Null
  } catch {
    # account may already exist, continue to login
  }

  $loginResp = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
    account = $Account
    password = $Password
    terminal = $Terminal
  }
  return $loginResp.data.token
}

Write-Host "[0/6] run suffix: $RunSuffix"

Write-Host "[1/6] login as STUDENT"
$studentAccount = "student_qa_$RunSuffix"
$studentPassword = "Password1"
$studentToken = Ensure-Login -Account $studentAccount -Password $studentPassword -Role "STUDENT" -Terminal "H5"

Write-Host "[2/6] create task"
$taskCreated = Invoke-Api -Method POST -Path "/tasks" -Headers @{
  Authorization = "Bearer $studentToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  title = "qa-task-$RunSuffix"
  description = "automated-acceptance"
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
$taskId = $taskCreated.data.taskId

Write-Host "[3/6] login as RUNNER"
$runnerAccount = "runner_qa_$RunSuffix"
$runnerPassword = "Password1"
$runnerToken = Ensure-Login -Account $runnerAccount -Password $runnerPassword -Role "RUNNER" -Terminal "MINI_PROGRAM"

Write-Host "[3.1] runner apply"
$applyResp = Invoke-Api -Method POST -Path "/runners/apply" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  applyReason = "qa-runner-apply"
}
$applicationId = $applyResp.data.id

Write-Host "[3.2] login as SUPER_ADMIN"
$superLogin = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = "superadmin"
  password = "Password1"
  terminal = "ADMIN"
}
$superToken = $superLogin.data.token

Write-Host "[3.3] create admin for approval"
$adminAccount = "admin_qa_$RunSuffix"
Invoke-Api -Method POST -Path "/super-admin/admins" -Headers @{
  Authorization = "Bearer $superToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  account = $adminAccount
  password = "Password1"
} | Out-Null

Write-Host "[3.4] login as ADMIN"
$adminLogin = Invoke-Api -Method POST -Path "/auth/login" -Headers @{} -Body @{
  account = $adminAccount
  password = "Password1"
  terminal = "ADMIN"
}
$adminToken = $adminLogin.data.token

Write-Host "[3.5] approve runner application"
Invoke-Api -Method POST -Path "/admin/runner-applications/$applicationId/approve" -Headers @{
  Authorization = "Bearer $adminToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body @{
  reviewReason = "qa-approved"
} | Out-Null

Write-Host "[4/6] grab task"
$grabResp = Invoke-Api -Method POST -Path "/tasks/$taskId/grab" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body $null

Write-Host "[5/6] complete task"
$completeResp = Invoke-Api -Method POST -Path "/tasks/$taskId/complete" -Headers @{
  Authorization = "Bearer $runnerToken"
  "Idempotency-Key" = [guid]::NewGuid().ToString()
} -Body $null

Write-Host "[6/6] verify detail"
$detailResp = Invoke-Api -Method GET -Path "/tasks/$taskId" -Headers @{
  Authorization = "Bearer $runnerToken"
} -Body $null

Write-Host "Task Status: $($detailResp.data.status)"
if ($detailResp.data.status -ne "COMPLETED") {
  Write-Error "Acceptance failed: expected COMPLETED, got $($detailResp.data.status)"
}

Write-Host "Acceptance passed." -ForegroundColor Green
