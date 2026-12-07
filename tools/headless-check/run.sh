#!/bin/sh
# Comprobacion SIN LibGDX real: compila core contra stubs minimos de la API y ejecuta LogicTest
# (fisica del salto, recorrido completo del nivel con un bot, jefe, monedas alcanzables, foso mortal).
# Requiere un JDK (javac). Uso:  sh tools/headless-check/run.sh
set -e
cd "$(dirname "$0")/../.."
OUT=$(mktemp -d)
javac -d "$OUT" -encoding UTF-8 $(find tools/headless-check/stubs core/src/main/java tools/headless-check/test -name '*.java')
java -cp "$OUT" com.lostkingdom.puss.LogicTest
