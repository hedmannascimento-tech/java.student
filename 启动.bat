@echo off
cd /d "%~dp0"
title 学生信息管理系统
set "JDK=%USERPROFILE%\.jdks\openjdk-27.0.1.1\bin"
if exist "%JDK%\javac.exe" (
  set "JAVAC=%JDK%\javac.exe"
  set "JAVAW=%JDK%\javaw.exe"
) else (
  set "JAVAC=javac"
  set "JAVAW=javaw"
)
if not exist "out\production\JingYu" mkdir "out\production\JingYu"
echo 正在编译代码...
"%JAVAC%" -encoding UTF-8 -cp "lib\mysql-connector-j-8.0.33.jar" -d "out\production\JingYu" src\studentinfomanagement\*.java
if errorlevel 1 (
  echo.
  echo 编译有错误，把上面的红字截图发我就行。
  pause
  exit /b 1
)
echo 启动程序...
start "" "%JAVAW%" -Dfile.encoding=UTF-8 -cp "out\production\JingYu;src;lib\mysql-connector-j-8.0.33.jar" studentinfomanagement.Main
exit /b 0
