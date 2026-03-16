$ErrorActionPreference = "Stop"

$env:JAVA_HOME = "C:\Program Files\Java\jdk-22"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

$maven = Join-Path $PSScriptRoot ".tools\apache-maven-3.9.9\bin\mvn.cmd"
$settings = Join-Path $PSScriptRoot "maven-settings.xml"

if (-not (Test-Path $maven)) {
    throw "Local Maven not found at $maven"
}

& $maven -s $settings spring-boot:run
