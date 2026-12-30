# Builds dist\simulator\simulator.exe, with Java included.
# Needs JDK 21 or later. Run it by double-clicking "Crear ejecutable.cmd".
$ErrorActionPreference = 'Stop'
$name = 'simulator'
$root = Split-Path $PSScriptRoot -Parent
$backend = Join-Path $root 'backend'
$dist = Join-Path $root 'dist'
$app = Join-Path $dist $name

$jpackage = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\jpackage.exe' }
if (-not $jpackage -or -not (Test-Path $jpackage)) {
    $command = Get-Command jpackage -ErrorAction SilentlyContinue
    if (-not $command) { throw 'jpackage not found. Install JDK 21 or later and set JAVA_HOME.' }
    $jpackage = $command.Source
}

if (Get-Process -Name $name -ErrorAction SilentlyContinue | Where-Object { $_.Path -like "$app\*" }) {
    throw "Close '$name' before building it again."
}

Push-Location $backend
try {
    & .\mvnw.cmd -B -ntp -q package
    if ($LASTEXITCODE -ne 0) { throw 'The build or its tests failed.' }
} finally {
    Pop-Location
}

# jpackage copies its whole input folder, so give it one holding only the jar.
$staging = Join-Path $backend 'target\desktop'
if (Test-Path $staging) { Remove-Item $staging -Recurse -Force }
New-Item -ItemType Directory $staging | Out-Null
$jar = Get-ChildItem (Join-Path $backend 'target\mortgage-simulator-*.jar') | Sort-Object LastWriteTime | Select-Object -Last 1
Copy-Item $jar.FullName (Join-Path $staging 'simulator.jar')

if (Test-Path $app) { Remove-Item $app -Recurse -Force }
& $jpackage --type app-image --name $name --dest $dist `
    --input $staging --main-jar simulator.jar `
    --icon (Join-Path $PSScriptRoot 'icon.ico') `
    --java-options '-Dmortgagesim.desktop=true' `
    --java-options '-Dfile.encoding=UTF-8' `
    --add-modules 'java.base,java.desktop,java.instrument,java.logging,java.management,java.naming,java.net.http,java.security.jgss,java.sql,jdk.crypto.ec,jdk.unsupported'
if ($LASTEXITCODE -ne 0) { throw 'jpackage failed.' }

Write-Host "Done: $app\$name.exe"
