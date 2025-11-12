<#
.SYNOPSIS
  Wrapper to prepare JDK21/Maven (using setup-jdk21.ps1), build the project, and run the produced JAR.

USAGE
  .\run-upgrade-and-run.ps1 [-JdkZipPath <path-to-jdk-zip>]

If you already downloaded a JDK zip, pass it with -JdkZipPath to avoid the script attempting to download large binaries.
#>

param(
    [string]$JdkZipPath
)

$root = Split-Path -Parent $MyInvocation.MyCommand.Definition

if ($JdkZipPath) {
    if (-not (Test-Path $JdkZipPath)) {
        Write-Error "Provided JDK zip path does not exist: $JdkZipPath"
        exit 1
    }
    New-Item -Path (Join-Path $root '.jdk') -ItemType Directory -Force | Out-Null
    Copy-Item -Path $JdkZipPath -Destination (Join-Path $root '.jdk\jdk21.zip') -Force
    Write-Host "Copied JDK zip to project .jdk folder."
}

Write-Host "Invoking setup-jdk21.ps1 (this will install/extract JDK and Maven locally and attempt a build)..."
try {
    powershell -ExecutionPolicy Bypass -File (Join-Path $root 'setup-jdk21.ps1') -InstallMaven
} catch {
    Write-Error "setup-jdk21.ps1 failed: $($_.Exception.Message)"
}

$buildLog = Join-Path $root 'upgrade-build.log'
if (Test-Path $buildLog) {
    $buildOutput = Get-Content $buildLog -Raw
    if ($buildOutput -match 'BUILD SUCCESS') {
        Write-Host "Maven build succeeded."
    } else {
        Write-Host "Maven build did not succeed. Check $buildLog for details."
        # Print top errors for convenience
        Select-String -Pattern 'ERROR|Exception|FAILURE' -Path $buildLog -SimpleMatch | Select-Object -First 50 | ForEach-Object { Write-Host $_ }
    }
} else {
    Write-Host "No build log found at $buildLog. The build may not have run."
}

# Try to locate a JDK installed by the setup script
$jdkCandidate = Get-ChildItem -Path (Join-Path $root '.jdk') -Directory -Recurse -ErrorAction SilentlyContinue | Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } | Select-Object -First 1
if ($jdkCandidate) {
    $javaExe = Join-Path $jdkCandidate.FullName 'bin\java.exe'
    Write-Host "Using local java at: $javaExe"
} else {
    Write-Host "Local JDK not found; falling back to system java on PATH."
    $javaExe = 'java'
}

# Find the built jar
$jar = Get-ChildItem -Path $root -Recurse -Include 'IOOPproject-*.jar' -ErrorAction SilentlyContinue | Select-Object -First 1
if ($jar) {
    Write-Host "Found jar: $($jar.FullName). Running with $javaExe and writing run.log..."
    try {
        & $javaExe -jar $jar.FullName *> (Join-Path $root 'run.log') 2>&1
        Write-Host "Run completed. See run.log for output."
    } catch {
        Write-Error "Failed to run jar: $($_.Exception.Message)"
    }
} else {
    Write-Host "No JAR found to run. If the build failed, fix build errors and re-run."
}
