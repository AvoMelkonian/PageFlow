$ErrorActionPreference = 'Stop'

mvn package
if ($LASTEXITCODE -ne 0) { throw 'Maven build failed.' }

$jar = 'target/pageflow-1.0-SNAPSHOT.jar'
$valid = 'examples/exam_portal.dsl'
$invalid = 'src/test/resources/semantic/invalid/I_undeclared.dsl'
$output = Join-Path $PSScriptRoot 'output/exam-portal'

Write-Host "Checking valid source: $valid"
java -jar $jar $valid --check-only
if ($LASTEXITCODE -ne 0) { throw 'Valid source failed --check-only.' }

Write-Host "Checking invalid source (expected diagnostics): $invalid"
java -jar $jar $invalid --check-only
if ($LASTEXITCODE -eq 0) { throw 'Invalid source unexpectedly passed --check-only.' }

Write-Host "Generating example into: $output"
java -jar $jar $valid -o $output --graph
if ($LASTEXITCODE -ne 0) { throw 'Code generation failed.' }

Write-Host "Start PHP server: php -S localhost:8000 -t `"$output`""
Write-Host "Render graph: dot -Tpng `"$(Join-Path $output 'nav.dot')`" -o `"$(Join-Path $output 'nav.png')`""
