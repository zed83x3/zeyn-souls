#!/bin/sh
# Needs JDK 25 and Gradle 9.8.0 on PATH.
set -e
for v in 26.2 26.3 26.4 26.4.1; do gradle build -PmcVersion=$v; done
mkdir -p dist && cp build/*/libs/Zeyn-Souls-*.jar dist/
