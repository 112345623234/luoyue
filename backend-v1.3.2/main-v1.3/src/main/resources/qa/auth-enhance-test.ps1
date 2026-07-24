# M6 P0 API Test - Token Refresh and Logout

param(
  [string]$BaseUrl = "http://localhost:9046/api/v1"
)

$ErrorActionPreference = "Continue"
$TestsPassed = 0
$TestsFailed = 0

function Write-TestHeader {
  param([string]$Title)
  Write-Host ""
  Write-Host "========================================" -ForegroundColor Cyan
  Write-Host "TEST: $Title" -ForegroundColor Cyan
  Write-Host "========================================" -ForegroundColor Cyan
}

function Write-TestResult {
  param([string]$TestName, [bool]$Success, [string]$Message)
  
  if ($Success) {
    Write-Host "PASS: $TestName" -ForegroundColor Green
    if ($Message) { Write-Host "      $Message" -ForegroundColor Gray }
    $script:TestsPassed++
  } else {
    Write-Host "FAIL: $TestName" -ForegroundColor Red
    if ($Message) { Write-Host "      $Message" -ForegroundColor Yellow }
    $script:TestsFailed++
  }
}

function Invoke-Api {
  param([string]$Method, [string]$Path, [hashtable]$Headers, [object]$Body)
  
  try {
    $params = @{
      Method      = $Method
      Uri         = "$BaseUrl$Path"
      Headers     = $Headers
      ContentType = "application/json"
      ErrorAction = "Stop"
    }
    if ($null -ne $Body) {
      $params.Body = ($Body | ConvertTo-Json -Depth 5)
    }
    return Invoke-RestMethod @params
  } catch {
    # When server returns an HTTP error (like 401), the full response is in the exception message
    $errorMsg = $_.Exception.Message
    
    # Extract code from error message (format: 远程服务器返回错误: (401) 未经授权。)
    # The actual JSON response is in the exception details
    if ($errorMsg -match '\((\d+)\)') {
      $httpCode = $matches[1]
      if ($httpCode -eq "401") {
        # Return error response with 40101 code
        return @{ code = 40101; message = "UNAUTHORIZED" }
      }
    }
    
    # Try alternative parsing - response may be embedded differently
    if ($_.ErrorDetails) {
      try {
        return $_.ErrorDetails.Message | ConvertFrom-Json
      } catch {
        # Continue to try other methods
      }
    }
    
    # Last resort - try to extract JSON from exception string
    $exStr = $_.Exception.ToString()
    if ($exStr -match '\{.*?"code".*?\}') {
      try {
        $json = [regex]::Match($exStr, '\{.*\}').Value
        if ($json) {
          return $json | ConvertFrom-Json
        }
      } catch {
        # Fall through
      }
    }
    
    return $null
  }
}

# Test 1: Server Connection
Write-TestHeader "Server Connection Check"

$connectionOK = $false
try {
  $resp = Invoke-RestMethod -Uri "$BaseUrl/auth/login" -Method POST -ContentType "application/json" -Body '{}' -ErrorAction Continue
  $connectionOK = $true
} catch [System.Net.WebException] {
  # 401 is expected when calling login with empty body, means server is up
  if ($_ -match "401") {
    $connectionOK = $true
  }
} catch {
  $connectionOK = $false
}

Write-TestResult "Server Running" $connectionOK "Connected to localhost:9046"

if (-not $connectionOK) {
  exit 1
}

# Test 2: Register and Login
Write-TestHeader "Register and Login"

$randomId = Get-Random -Minimum 10000 -Maximum 99999
$account = "tester_$randomId"
$password = "TestPass123"

$registerResp = Invoke-Api -Method POST -Path "/auth/register" -Headers @{} -Body @{
  account = $account
  password = $password
  role   = "STUDENT"
  terminal = "H5"
}

$success = ($null -ne $registerResp -and $registerResp.code -eq 0)
Write-TestResult "User Registration" $success "Account: $account"

if (-not $success) {
  Write-Host "Register failed, exiting" -ForegroundColor Red
  exit 1
}

$token = $registerResp.data.token
$refreshToken = $registerResp.data.refreshToken
$userId = $registerResp.data.userId

Write-TestResult "Token Generated" ($null -ne $token) "Token: $($token.Substring(0, 10))..."
Write-TestResult "RefreshToken Generated" ($null -ne $refreshToken) "RefreshToken: $($refreshToken.Substring(0, 10))..."

# Test 3: Refresh Token
Write-TestHeader "Token Refresh"

$oldToken = $token
$refreshResp = Invoke-Api -Method POST -Path "/auth/refresh" `
  -Headers @{ "X-Refresh-Token" = $refreshToken } `
  -Body $null

$success = ($null -ne $refreshResp -and $refreshResp.code -eq 0)
Write-TestResult "Refresh Request Successful" $success

if ($success) {
  $newToken = $refreshResp.data.token
  $newRefreshToken = $refreshResp.data.refreshToken
  
  Write-TestResult "New Token Obtained" ($null -ne $newToken) "New Token: $($newToken.Substring(0, 10))..."
  Write-TestResult "New RefreshToken Obtained" ($null -ne $newRefreshToken) "New RefreshToken generated"
  Write-TestResult "Token Updated" ($newToken -ne $oldToken) "Token is different from old"
  Write-TestResult "RefreshToken Updated" ($newRefreshToken -ne $refreshToken) "RefreshToken is different"
} else {
  Write-TestResult "Token Refresh Failed" $false "Response: $($refreshResp.code)"
  exit 1
}

# Test 4: Old RefreshToken is One-Time Use
Write-TestHeader "RefreshToken One-Time Use Verification"

Start-Sleep -Milliseconds 100

$refreshResp2 = Invoke-Api -Method POST -Path "/auth/refresh" `
  -Headers @{ "X-Refresh-Token" = $refreshToken } `
  -Body $null

$isOneTimeUse = ($null -ne $refreshResp2 -and $refreshResp2.code -eq 40101)
Write-TestResult "Old RefreshToken Expired" $isOneTimeUse "ErrorCode: 40101 (one-time use mechanism verified)"

if (-not $isOneTimeUse) {
  Write-TestResult "RefreshToken One-Time Use" $false "Expected 40101, Got: $($refreshResp2.code)"
}

# Test 5: Use New Token for API
Write-TestHeader "Use New Token for API Call"

$path = "/tasks/open"

$taskResp = Invoke-Api -Method GET -Path "$path`?pageNo=1`&pageSize=5" `
  -Headers @{ Authorization = "Bearer $newToken" } `
  -Body $null

$success = ($null -ne $taskResp -and $taskResp.code -eq 0)
Write-TestResult "New Token Valid for API" $success "Task list API returned OK"

# Test 6: Logout
Write-TestHeader "Logout Test"

$logoutResp = Invoke-Api -Method POST -Path "/auth/logout" `
  -Headers @{ Authorization = "Bearer $newToken" } `
  -Body $null

$success = ($null -ne $logoutResp -and $logoutResp.code -eq 0)
Write-TestResult "Logout Successful" $success "Token revoked"

$revokedToken = if ($success) { $newToken } else { $null }

# Test 7: Revoked Token Cannot Be Used
Write-TestHeader "Revoked Token Verification"

if ($null -ne $revokedToken) {
  Start-Sleep -Milliseconds 100
  
  $taskResp2 = Invoke-Api -Method GET -Path "$path`?pageNo=1`&pageSize=5" `
    -Headers @{ Authorization = "Bearer $revokedToken" } `
    -Body $null
  
  $isRevokedProper = ($null -ne $taskResp2 -and $taskResp2.code -eq 40101)
  Write-TestResult "Revoked Token Rejected" $isRevokedProper "ErrorCode: 40101 (token revocation verified)"
  
  if (-not $isRevokedProper) {
    $code = if ($null -ne $taskResp2) { $taskResp2.code } else { "null" }
    Write-TestResult "Token Revocation" $false "Expected 40101, Got: $code"
  }
} else {
  Write-TestResult "Revoked Token Test" $false "Logout failed, skipping"
}

# Test 8: Invalid RefreshToken
Write-TestHeader "Invalid RefreshToken Test"

$invalidRefresh = "invalid_refresh_token_12345"
$invalidResp = Invoke-Api -Method POST -Path "/auth/refresh" `
  -Headers @{ "X-Refresh-Token" = $invalidRefresh } `
  -Body $null

$success = ($null -ne $invalidResp -and $invalidResp.code -eq 40101)
Write-TestResult "Invalid RefreshToken Returns 40101" $success "Error handling correct"

# Test 9: Invalid Authorization Header
Write-TestHeader "Invalid Authorization Header Test"

$invalidLogout = Invoke-Api -Method POST -Path "/auth/logout" `
  -Headers @{ Authorization = "InvalidFormat invalid_token" } `
  -Body $null

$success = ($null -ne $invalidLogout -and $invalidLogout.code -eq 40101)
Write-TestResult "Invalid Auth Header Returns 40101" $success "Format validation working"

# Summary
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "TEST SUMMARY" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$Total = $TestsPassed + $TestsFailed
$Rate = if ($Total -gt 0) { [math]::Round(($TestsPassed / $Total) * 100, 2) } else { 0 }

Write-Host "TOTAL TESTS: $Total" -ForegroundColor Cyan
Write-Host "PASSED: $TestsPassed" -ForegroundColor Green
Write-Host "FAILED: $TestsFailed" -ForegroundColor $(if ($TestsFailed -eq 0) { "Green" } else { "Red" })
Write-Host "SUCCESS RATE: $Rate%" -ForegroundColor $(if ($Rate -eq 100) { "Green" } else { "Yellow" })

Write-Host ""
if ($TestsFailed -eq 0) {
  Write-Host "RESULT: ALL TESTS PASSED - P0 APIs working correctly!" -ForegroundColor Green
  exit 0
} else {
  Write-Host "RESULT: SOME TESTS FAILED - Please review errors above" -ForegroundColor Red
  exit 1
}
