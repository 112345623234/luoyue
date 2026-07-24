param(
    [switch]$RunCompile
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..\..\..")
Set-Location $repoRoot

Write-Host "[repo-check] root: $repoRoot"

$status = git status --porcelain
$changed = @()
if ($status) {
    $changed = $status -split "`n" | Where-Object { $_.Trim().Length -gt 0 }
}

$allowedPrefixes = @(
    "README.md",
    "pom.xml",
    "docs/",
    "src/main/java/org/example/App.java",
    "src/main/java/org/example/config/SwaggerConfig.java",
    "src/main/java/org/example/errand/",
    "src/main/java/org/example/mapper/errand/",
    "src/main/resources/",
    "src/test/java/org/example/errand/"
)

$plannedLegacyDeletePrefixes = @(
    "src/main/java/org/example/aop/",
    "src/main/java/org/example/common/",
    "src/main/java/org/example/config/exception/",
    "src/main/java/org/example/controller/",
    "src/main/java/org/example/dto/",
    "src/main/java/org/example/entity/",
    "src/main/java/org/example/mapper/activity/",
    "src/main/java/org/example/mapper/basic/",
    "src/main/java/org/example/mapper/failed/",
    "src/main/java/org/example/mapper/sys/",
    "src/main/java/org/example/mq/",
    "src/main/java/org/example/service/",
    "src/main/java/org/example/task/",
    "src/main/java/org/example/utils/",
    "src/main/java/org/example/vo/",
    "src/main/resources/mapper/",
    "docs/01-",
    "docs/02-",
    "docs/03-",
    "docs/04-",
    "docs/05-",
    "docs/06-",
    "docs/07-",
    "docs/08-",
    "docs/09-",
    "docs/10-",
    "docs/11-",
    "docs/12-",
    "docs/13-",
    "docs/14-",
    "docs/15-",
    "docs/16-",
    "docs/17-",
    "docs/18-",
    "docs/19-",
    "docs/20-",
    "docs/21-",
    "docs/23-"
)

$unrelated = New-Object System.Collections.Generic.List[string]
$plannedCleanup = New-Object System.Collections.Generic.List[string]

foreach ($line in $changed) {
    if ($line.Length -lt 4) { continue }
    $state = $line.Substring(0, 2).Trim()
    $path = $line.Substring(3).Trim()
    if ($path.StartsWith('"') -and $path.EndsWith('"')) {
        $path = $path.Substring(1, $path.Length - 2)
    }
    $normalized = $path.Replace("\\", "/")

    if ($state -eq "D") {
        $isPlanned = $false
        foreach ($prefix in $plannedLegacyDeletePrefixes) {
            if ($normalized.StartsWith($prefix)) {
                $isPlanned = $true
                break
            }
        }
        if ($isPlanned) {
            $plannedCleanup.Add($normalized)
            continue
        }
    }

    $isAllowed = $false
    foreach ($prefix in $allowedPrefixes) {
        if ($normalized.StartsWith($prefix)) {
            $isAllowed = $true
            break
        }
    }
    if (-not $isAllowed) {
        $unrelated.Add($normalized)
    }
}

$trackedFiles = git ls-files
$conflictFiles = New-Object System.Collections.Generic.List[string]
foreach ($f in $trackedFiles) {
    $content = git grep -n "^<<<<<<< |^=======|^>>>>>>> " -- "$f" 2>$null
    if ($LASTEXITCODE -eq 0 -and $content) {
        $conflictFiles.Add($f)
    }
}

Write-Host "`n[summary]"
Write-Host "changed-count: $($changed.Count)"
Write-Host "planned-cleanup-count: $($plannedCleanup.Count)"
Write-Host "unrelated-count: $($unrelated.Count)"
Write-Host "conflict-marker-count: $($conflictFiles.Count)"

if ($plannedCleanup.Count -gt 0) {
    Write-Host "`n[planned-legacy-cleanup-items]"
    $plannedCleanup | Sort-Object -Unique | ForEach-Object { Write-Host "- $_" }
}

if ($unrelated.Count -gt 0) {
    Write-Host "`n[unrelated-or-noisy-items]"
    $unrelated | Sort-Object -Unique | ForEach-Object { Write-Host "- $_" }
}

if ($conflictFiles.Count -gt 0) {
    Write-Host "`n[conflict-markers-found]"
    $conflictFiles | Sort-Object -Unique | ForEach-Object { Write-Host "- $_" }
}

if ($RunCompile) {
    Write-Host "`n[compile-check] running: mvn -q -DskipTests compile"
    mvn -q -DskipTests compile
    if ($LASTEXITCODE -ne 0) {
        throw "compile failed"
    }
}

if ($unrelated.Count -eq 0 -and $conflictFiles.Count -eq 0) {
    Write-Host "`n[result] CLEAN"
} else {
    Write-Host "`n[result] ATTENTION NEEDED"
    Write-Host "suggestion: review unrelated list and remove by git rm or physical delete before commit"
}
