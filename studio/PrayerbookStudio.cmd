@echo off
setlocal
set "STUDIO=%~dp0build\install\PrayerbookStudio"
if not exist "%JAVA_HOME%\bin\java.exe" set "JAVA_HOME=%ProgramFiles%\Android\Android Studio\jbr"
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo Set JAVA_HOME to a JDK or install Android Studio.
    pause
    exit /b 1
)
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
if not exist "%STUDIO%\lib\studio.jar" (
    pushd "%~dp0.."
    call gradlew.bat :studio:installDist
    if errorlevel 1 (
        popd
        pause
        exit /b 1
    )
    popd
)
if /i "%~1"=="--check" (
    "%JAVA_HOME%\bin\java.exe" --dry-run -cp "%STUDIO%\lib\*" prayerbook.studio.MainKt
    if errorlevel 1 exit /b 1
    echo Studio launcher ready.
    exit /b 0
)
start "Prayerbook Studio" "%JAVA_HOME%\bin\javaw.exe" --enable-native-access=ALL-UNNAMED -cp "%STUDIO%\lib\*" prayerbook.studio.MainKt
