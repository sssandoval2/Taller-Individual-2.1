@echo off
setlocal
rem Maven Wrapper simplificado: descarga Maven 3.9.11 la primera vez y lo reutiliza.
set "MVN_VER=3.9.11"
if "%JAVA_HOME%"=="" for /f "delims=" %%J in ('where java 2^>nul') do if "%JAVA_HOME%"=="" set "JAVA_HOME=%%~dpJ.."
set "MVN_DIR=%USERPROFILE%\.m2\wrapper\apache-maven-%MVN_VER%"
if not exist "%MVN_DIR%\bin\mvn.cmd" (
  echo Descargando Maven %MVN_VER% ...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; New-Item -ItemType Directory -Force -Path \"$env:USERPROFILE\.m2\wrapper\" | Out-Null; Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VER%/apache-maven-%MVN_VER%-bin.zip' -OutFile \"$env:TEMP\maven.zip\"; Expand-Archive -Force \"$env:TEMP\maven.zip\" \"$env:USERPROFILE\.m2\wrapper\""
)
call "%MVN_DIR%\bin\mvn.cmd" %*
endlocal & exit /b %ERRORLEVEL%
