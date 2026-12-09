<#
.SYNOPSIS
    Compiles and starts the Online Event Management System on Embedded Apache Tomcat 10.1.
#>
$ErrorActionPreference = "Stop"

if (-not $env:JAVA_HOME) {
    $jdk = Get-ChildItem "C:\Program Files\Java" -Directory -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
    if ($jdk) {
        $env:JAVA_HOME = $jdk.FullName
    }
}

$mvnCmd = Get-Command mvn -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (-not $mvnCmd) {
    $bundled = Get-ChildItem "C:\Program Files\JetBrains" -Recurse -Filter "mvn.cmd" -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($bundled) {
        $mvnCmd = $bundled.FullName
    }
}

if (-not $mvnCmd) {
    Write-Error "Maven (mvn) not found on PATH or inside JetBrains IntelliJ IDEA."
    exit 1
}

Write-Host "Using JAVA_HOME: $env:JAVA_HOME"
Write-Host "Using Maven    : $mvnCmd"

& $mvnCmd compile exec:java
