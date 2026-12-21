@echo off
call gradlew.bat clean :plantuml-js:jsBuild -Pfast
if errorlevel 1 exit /b %errorlevel%
cd targets/plantuml-js/build/generated/teavm/js
python -m http.server 8080