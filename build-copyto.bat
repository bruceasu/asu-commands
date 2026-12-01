call mvn clean package
if errorlevel 1 exit /b 1
copy /y target\asu-commands-1.1.0-SNAPSHOT.jar d:\green\acli\plugins\