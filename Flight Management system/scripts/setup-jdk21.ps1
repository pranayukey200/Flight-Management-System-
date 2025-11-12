<#
.SYNOPSIS
  Helper script to prepare a local JDK21 and optional local Maven for building the project.

USAGE
  .\setup-jdk21.ps1 [-InstallMaven]

NOTES
  - Designed to be run from the project scripts folder. If a JDK zip already exists at ./.jdk/jdk21.zip,
    the script will skip downloading and extract that.
  - If running behind restricted network, download the JDK zip manually and place it at scripts/.jdk/jdk21.zip
<#
.SYNOPSIS
  Helper script to prepare a local JDK21 and optional local Maven for building the project.

USAGE
  .\setup-jdk21.ps1 [-InstallMaven]

NOTES
  - Designed to be run from the project scripts folder. If a JDK zip already exists at ./.jdk/jdk21.zip,
    the script will skip downloading and extract that.
  - If running behind restricted network, download the JDK zip manually and place it at scripts/.jdk/jdk21.zip
#>

param(
    [switch]$InstallMaven
)

$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $MyInvocation.MyCommand.Definition
$jdkRoot = Join-Path $root '.jdk'
New-Item -Path $jdkRoot -ItemType Directory -Force | Out-Null

Write-Host 'Checking current Java version...'
$javaVersionOutput = ''
try {
    $javaVersionOutput = (& java -version) 2>&1 | Out-String
} catch {
    $javaVersionOutput = $_.Exception.Message
}

if ($javaVersionOutput -and $javaVersionOutput -match 'version\s+"?21') {
    Write-Host 'Java 21 is already available on PATH.'
    Write-Host $javaVersionOutput
    return
}

Write-Host 'Java 21 not found in PATH. Preparing to download/extract Temurin JDK 21 (local install).'

$downloadUrl = $null
try {
    $apiUrl = 'https://api.github.com/repos/adoptium/temurin21-binaries/releases/latest'
    $rel = Invoke-RestMethod -Uri $apiUrl -UseBasicParsing -ErrorAction Stop
    $asset = $rel.assets | Where-Object { $_.name -match 'jdk' -and $_.name -match 'windows' -and $_.name -match 'x64' -and $_.name -match 'hotspot' -and $_.name -match '\.zip$' -and $_.name -notmatch 'debug' } | Select-Object -First 1
    if ($asset -and $asset.browser_download_url) {
        $downloadUrl = $asset.browser_download_url
        Write-Host ('Found Temurin asset: ' + $asset.name)
    }
} catch {
    Write-Host ('Warning: failed to query GitHub API: ' + $_.Exception.Message)
}

if (-not $downloadUrl) {
    Write-Host 'Falling back to static Temurin download URL pattern (may 404).'
    $downloadUrl = 'https://github.com/adoptium/temurin21-binaries/releases/latest/download/OpenJDK21U-jdk_x64_windows_hotspot.zip'
}

$zipPath = Join-Path $jdkRoot 'jdk21.zip'
if (Test-Path $zipPath) {
    Write-Host ('Found existing JDK zip at ' + $zipPath + ' — skipping download.')
} else {
    Write-Host ('Downloading JDK 21 from: ' + $downloadUrl)
    try {
        Invoke-WebRequest -Uri $downloadUrl -OutFile $zipPath -UseBasicParsing -ErrorAction Stop
    } catch {
        Write-Host ('Download failed. Please manually download JDK21 and place the zip at: ' + $zipPath)
        throw
    }
}

Write-Host 'Extracting JDK...'
Expand-Archive -Path $zipPath -DestinationPath $jdkRoot -Force
Remove-Item $zipPath -Force

# Locate extracted JDK home by searching for bin\java.exe
$jdkCandidate = Get-ChildItem -Path $jdkRoot -Directory -Recurse -ErrorAction SilentlyContinue | Where-Object { Test-Path (Join-Path $_.FullName 'bin\java.exe') } | Select-Object -First 1
if ($jdkCandidate) {
    $jdkHome = $jdkCandidate.FullName
    Write-Host ('Using JDK home: ' + $jdkHome)
} else {
    $firstDir = Get-ChildItem -Path $jdkRoot | Where-Object { $_.PSIsContainer } | Select-Object -First 1
    if (-not $firstDir) { throw 'Unable to find extracted JDK directory under ' + $jdkRoot }
    $jdkHome = $firstDir.FullName
    Write-Host ('Fallback JDK home: ' + $jdkHome)
}

$env:JAVA_HOME = $jdkHome
$env:Path = $jdkHome + '\\bin;' + $env:Path

Write-Host 'Verifying installation using local JDK...'
try {
    & (Join-Path $jdkHome 'bin\java.exe') -version 2>&1 | ForEach-Object { Write-Host $_ }
} catch {
    Write-Host 'Failed to run java from the extracted JDK. You may need to set JAVA_HOME manually.'
}

if ($InstallMaven) {
    Write-Host 'Installing Maven (local)...'
    $mavenRoot = Join-Path $root '.maven'
    New-Item -Path $mavenRoot -ItemType Directory -Force | Out-Null
    $mavenZip = Join-Path $mavenRoot 'maven.zip'
    $mavenUrl = 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip'
    try {
        Invoke-WebRequest -Uri $mavenUrl -OutFile $mavenZip -UseBasicParsing -ErrorAction Stop
        Expand-Archive -Path $mavenZip -DestinationPath $mavenRoot -Force
        Remove-Item $mavenZip -Force
        $mavenDir = Get-ChildItem -Path $mavenRoot | Where-Object { $_.PSIsContainer } | Select-Object -First 1
        $mavenHome = $mavenDir.FullName
        $env:MAVEN_HOME = $mavenHome
        $env:Path = $mavenHome + '\\bin;' + $env:Path
    } catch {
        Write-Host ('Failed to download/install Maven automatically: ' + $_.Exception.Message)
        throw
    }

    try {
        Write-Host 'Maven version:'
        & mvn -version 2>&1 | ForEach-Object { Write-Host $_ }
    } catch {
        Write-Host 'mvn not found or failed to run version check.'
    }

    try {
        $logPath = Join-Path $root 'upgrade-build.log'
        Write-Host ('Running: mvn -U -B clean package (logging to ' + $logPath + ')')
        & mvn -U -B clean package *> $logPath 2>&1
        if ($LASTEXITCODE -eq 0) {
            Write-Host ('Maven build succeeded. Log: ' + $logPath)
        } else {
            Write-Host ('Maven build completed with errors (exit code ' + $LASTEXITCODE + '). See ' + $logPath + ' for details.')
        }
    } catch {
        Write-Host 'Failed to run Maven build automatically. Check upgrade-build.log for partial output.'
    }
}

Write-Host 'Local JDK 21 setup complete. To persist across sessions, run (as admin):'
Write-Host ('  setx JAVA_HOME "' + $jdkHome + '"')
Write-Host ('  setx PATH "' + ($jdkHome + '\\bin;%PATH%') + '"')

Write-Host 'You can now run: mvn -U clean package'
#>
