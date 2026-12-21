#!/bin/bash
set -e
./gradlew clean :plantuml-js:jsBuild -Pfast
cd targets/plantuml-js/build/generated/teavm/js
python3 -m http.server 8080
