@echo off
REM Levanta usuarios-service (8081), checkins-service (8082) y citas-service (8083). NO requiere instalar Maven (usa mvnw).
REM Requiere JDK 17 o superior e internet la primera vez (descarga Maven y las librerias).
start "usuarios-service 8081" cmd /k "cd /d %~dp0usuarios-service && mvnw.cmd spring-boot:run"
echo Esperando 40 segundos a que arranque usuarios-service...
timeout /t 40 /nobreak >nul
start "checkins-service 8082" cmd /k "cd /d %~dp0checkins-service && mvnw.cmd spring-boot:run"
start "citas-service 8083" cmd /k "cd /d %~dp0citas-service && mvnw.cmd spring-boot:run"
