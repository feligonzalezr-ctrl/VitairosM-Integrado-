@echo off
REM Ejecuta Maven sin necesidad de instalarlo: la primera vez lo descarga en %USERPROFILE%\.m2
REM Uso:  mvnw.cmd spring-boot:run
setlocal
set "MVN_HOME=%USERPROFILE%\.m2\apache-maven-3.9.9"
if not exist "%MVN_HOME%\bin\mvn.cmd" (
  echo Descargando Maven 3.9.9, espera un momento...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; $z=Join-Path $env:TEMP 'apache-maven-3.9.9-bin.zip'; Invoke-WebRequest 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip' -OutFile $z; Expand-Archive -Force -Path $z -DestinationPath '%USERPROFILE%\.m2'"
)
if not exist "%MVN_HOME%\bin\mvn.cmd" (
  echo No se pudo descargar Maven. Instalalo con:  winget install Apache.Maven
  exit /b 1
)
call "%MVN_HOME%\bin\mvn.cmd" %*
