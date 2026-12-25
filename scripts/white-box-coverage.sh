#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out=$(mktemp -d "$PWD/.white-box.XXXXXX")
trap 'rm -rf "$out"' EXIT
export TMPDIR="$out"
source_file=../src/main/java/banking/BankingSystemCodePackage.java

fetch() {
    curl -fsSL --retry 2 "https://repo.maven.apache.org/maven2/$1" -o "$out/$2"
    printf '%s  %s\n' "$3" "$out/$2" | shasum -a 256 -c -
}

fetch org/junit/platform/junit-platform-console-standalone/1.11.0/junit-platform-console-standalone-1.11.0.jar junit.jar \
    9f4e94c9d30fe65b6cdc9a067bf83a22c724ccb0ce6878ba2368225e0d302095
fetch org/jacoco/org.jacoco.agent/0.8.13/org.jacoco.agent-0.8.13-runtime.jar agent.jar \
    47e700ccb0fdb9e27c5241353f8161938f4e53c3561dd35e063c5fe88dc3349b
fetch org/jacoco/org.jacoco.cli/0.8.13/org.jacoco.cli-0.8.13-nodeps.jar cli.jar \
    8f748683833d4dc4d72cea5d6b43f49344687b831e0582c97bcb9b984e3de0a3

javac --release 17 -g -d "$out/main" "$source_file"
javac --release 17 -cp "$out/junit.jar:$out/main" -d "$out/tests" ../src/test/java/banking/WhiteBoxTest.java
java "-javaagent:$out/agent.jar=destfile=$out/test.exec,includes=banking.*" \
    -jar "$out/junit.jar" execute -cp "$out/main" -cp "$out/tests" \
    -c banking.WhiteBoxTest --fail-if-no-tests --details=summary
java -jar "$out/cli.jar" report "$out/test.exec" --classfiles "$out/main" --csv "$out/report.csv"
cat "$out/report.csv"
