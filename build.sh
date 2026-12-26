#!/bin/sh
# SPDX-License-Identifier: Apache-2.0
set -eu
cd "$(dirname "$0")"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/classes/META-INF" "$work/tests" dist
cp LICENSE "$work/classes/META-INF/LICENSE"
javac -encoding UTF-8 -source 17 -target 17 -d "$work/classes" Mapper.java LightTuning.java ColorCalibration.java
printf 'Implementation-Title: Amblight Core\nImplementation-Version: 0.1.0\n' > "$work/MANIFEST.MF"
jar --create --file "$work/core.jar" --manifest "$work/MANIFEST.MF" --date=2026-12-26T00:00:00Z -C "$work/classes" .
javac -encoding UTF-8 -cp "$work/core.jar" -d "$work/tests" ./*Test.java examples/Example.java
for test in org.amblight.core.MapperTest org.amblight.core.ColorCalibrationTest LightTuningTest; do
    java -cp "$work/core.jar:$work/tests" "$test"
done
test "$(java -cp "$work/core.jar:$work/tests" Example)" = 660000
cp "$work/core.jar" dist/amblight-core-0.1.0.jar
