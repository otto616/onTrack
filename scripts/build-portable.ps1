# Genera una carpeta portable (dist\GestorDocumental) amb l'app + un Java propi,
# perque els usuaris puguin obrir-la fent doble clic sense instal·lar res.
#
# Requisits per EXECUTAR aquest script (nomes a l'ordinador de qui compila,
# no als usuaris finals):
#   - JDK 21+ (el projecte fa servir Java 25) amb "java", "jlink" i "jar" al PATH.
#   - Maven ("mvn") al PATH, o edita $MvnCmd mes avall si en fas servir un altre.
#
# Us: obre PowerShell en aquesta carpeta i executa:
#     .\scripts\build-portable.ps1

$ErrorActionPreference = "Stop"

$MvnCmd = "mvn"

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

$distName = "GestorDocumental"
$distRoot = Join-Path $root "dist\$distName"

Write-Host "== 1/4 Compilant l'aplicacio ($MvnCmd package) ==" -ForegroundColor Cyan
& $MvnCmd -q clean package -DskipTests
if ($LASTEXITCODE -ne 0) { throw "Ha fallat '$MvnCmd package'." }

$jar = Get-ChildItem (Join-Path $root "target") -Filter "onTrack-*.jar" |
    Where-Object { $_.Name -notlike "*sources*" -and $_.Name -notlike "*javadoc*" } |
    Select-Object -First 1
if (-not $jar) { throw "No s'ha trobat cap .jar generat a target\." }

Write-Host "== 2/4 Preparant la carpeta de sortida ==" -ForegroundColor Cyan
if (Test-Path $distRoot) { Remove-Item $distRoot -Recurse -Force }
New-Item -ItemType Directory -Path (Join-Path $distRoot "app") -Force | Out-Null
Copy-Item $jar.FullName (Join-Path $distRoot "app\app.jar")

Write-Host "== 3/4 Generant un Java portable (jlink) ==" -ForegroundColor Cyan
$jlink = Get-Command jlink -ErrorAction SilentlyContinue
if (-not $jlink) { throw "No es troba 'jlink' al PATH. Cal un JDK (no nomes un JRE) 21+ instal·lat i afegit al PATH." }

& jlink --add-modules ALL-MODULE-PATH --strip-debug --no-header-files --no-man-pages --compress=2 --output (Join-Path $distRoot "jre")
if ($LASTEXITCODE -ne 0) { throw "Ha fallat 'jlink'." }

Write-Host "== 4/4 Copiant els llancadors ==" -ForegroundColor Cyan
Copy-Item (Join-Path $root "scripts\portable-launcher\*") $distRoot -Recurse -Force

Write-Host ""
Write-Host "Fet! Carpeta portable creada a:" -ForegroundColor Green
Write-Host "  $distRoot"
Write-Host ""
Write-Host "Seguent pas: comprimeix aquesta carpeta en un .zip i comparteix-la"
Write-Host "amb els usuaris. Nomes cal que la descomprimeixin i facin doble clic"
Write-Host "a Iniciar-Gestor.bat -- no necessiten tenir Java instal·lat."
