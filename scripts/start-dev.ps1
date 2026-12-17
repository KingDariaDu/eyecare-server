#requires -Version 5.1
<#
.SYNOPSIS
  一键启动 eyecare 开发环境（MySQL + Spring Boot 后端）。
.DESCRIPTION
  自动检测并启动本机 MySQL 8（3306），再以独立 java.exe 进程启动打包好的 jar（8888）。
  日志写到 logs\app.log / logs\app-error.log，便于排查启动失败。
.PARAMETER Build
  启动前先执行 mvnw.cmd clean package -DskipTests。
.PARAMETER SkipTests
  配合 -Build：打包时跳过测试（默认就是跳过；加 -WithTests 才跑单元测试）。
.PARAMETER WithTests
  配合 -Build：打包时执行 ApiMockMvcTests。
.PARAMETER Stop
  只停止占用 8888 的后端进程，然后退出。
.PARAMETER MySQLHome
  便携版 MySQL 目录，默认 E:\QQData\mysql-8.0.31-winx64。
.EXAMPLE
  .\scripts\start-dev.ps1 -Build
.EXAMPLE
  .\scripts\start-dev.ps1 -Stop
#>
param(
  [switch]$Build,
  [switch]$WithTests,
  [switch]$Stop,
  [string]$MySQLHome = "E:\QQData\mysql-8.0.31-winx64",
  [string]$JavaHome = "C:\Program Files\Java\jdk-17.0.2"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $PSScriptRoot
$LogDir = Join-Path $Root "logs"
if (-not (Test-Path $LogDir)) { New-Item -ItemType Directory -Path $LogDir | Out-Null }
$AppLog = Join-Path $LogDir "app.log"
$ErrLog = Join-Path $LogDir "app-error.log"

function Get-PortPid([int]$Port) {
  $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
  if ($conn) { return $conn.OwningProcess }
  return 0
}

function Stop-Backend {
  $pid8888 = Get-PortPid 8888
  if ($pid8888 -ne 0) {
    Write-Host "[stop] 停止占用 8888 的进程 PID=$pid8888" -ForegroundColor Yellow
    Stop-Process -Id $pid8888 -Force
    Start-Sleep -Seconds 2
  } else {
    Write-Host "[stop] 8888 未被占用" -ForegroundColor DarkGray
  }
}

if ($Stop) { Stop-Backend; Write-Host "[ok] 后端已停止"; exit 0 }

# 1. MySQL
$mysqlPid = Get-PortPid 3306
if ($mysqlPid -eq 0) {
  $mysqld = Join-Path $MySQLHome "bin\mysqld.exe"
  $ini = Join-Path $MySQLHome "my.ini"
  if (-not (Test-Path $mysqld)) { throw "找不到 mysqld.exe：$mysqld" }
  Write-Host "[db] 启动 MySQL：$mysqld" -ForegroundColor Cyan
  Start-Process -FilePath $mysqld -ArgumentList "--defaults-file=$ini" -WindowStyle Hidden
  for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    if ((Get-PortPid 3306) -ne 0) { break }
  }
  if ((Get-PortPid 3306) -eq 0) { throw "MySQL 启动超时，检查 $MySQLHome\my.ini 与 data 目录" }
  Write-Host "[db] MySQL 已就绪 3306" -ForegroundColor Green
} else {
  Write-Host "[db] MySQL 已在运行 PID=$mysqlPid" -ForegroundColor DarkGray
}

# 2. 打包（先停后端，避免 jar 被进程占用导致 clean 删不掉）
if ($Build) {
  Stop-Backend
  $env:JAVA_HOME = $JavaHome
  $env:Path = (Join-Path $JavaHome "bin") + ";" + $env:Path
  $testArg = if ($WithTests) { "-DskipTests=false" } else { "-DskipTests" }
  Write-Host "[build] mvnw clean package $testArg" -ForegroundColor Cyan
  Push-Location $Root
  try { & (Join-Path $Root "mvnw.cmd") clean package $testArg } finally { Pop-Location }
  if ($LASTEXITCODE -ne 0) { throw "Maven 构建失败，退出码 $LASTEXITCODE" }
}

# 3. 后端
Stop-Backend
$jar = Join-Path $Root "target\eyecare-server-0.0.1-SNAPSHOT.jar"
if (-not (Test-Path $jar)) { throw "找不到 $jar，请先运行 .\scripts\start-dev.ps1 -Build" }
$java = Join-Path $JavaHome "bin\java.exe"
if (-not (Test-Path $java)) { throw "找不到 java.exe：$java（可用 -JavaHome 指定 JDK 17）" }
Write-Host "[app] 启动后端：$jar" -ForegroundColor Cyan
Start-Process -FilePath $java -ArgumentList "-jar", "`"$jar`"" -WorkingDirectory $Root -RedirectStandardOutput $AppLog -RedirectStandardError $ErrLog -WindowStyle Hidden
for ($i = 0; $i -lt 60; $i++) {
  Start-Sleep -Seconds 1
  if ((Get-PortPid 8888) -ne 0) { break }
}
if ((Get-PortPid 8888) -eq 0) { throw "后端启动超时，查看 $ErrLog" }

Write-Host ""
Write-Host "[ok] 后端已启动 PID=$(Get-PortPid 8888)" -ForegroundColor Green
Write-Host "     接口文档  http://localhost:8888/doc.html"
Write-Host "     管理后台  http://localhost:8888/admin/"
Write-Host "     默认管理员 admin / 123456"
Write-Host "     日志      $AppLog"
Write-Host "     停止      .\scripts\start-dev.ps1 -Stop"
