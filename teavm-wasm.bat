@echo off
rem Experimental: builds both TeaVM engines (JS + Wasm GC) side by side,
rem then serves them. Open http://localhost:8080/bench.html to compare them.
rem
rem Extra arguments are passed to Gradle, e.g. the diagnostic switches:
rem   teavm-wasm.bat -PjsStrict=true
rem   teavm-wasm.bat -PwasmStrict=false
rem   teavm-wasm.bat -PwasmDebug=true     (then open bench.html?wasmdebug)
call gradlew.bat clean :plantuml-js:wasmBuild -Pfast %*
if errorlevel 1 exit /b %errorlevel%
pushd targets\plantuml-js\build\generated\teavm\js
python -m http.server 8080
popd
