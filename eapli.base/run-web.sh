#!/usr/bin/env bash
JAR="exemplo.app.web/target/exemplo.app.web-1.4.0-SNAPSHOT.jar"

if [[ ! -f "$JAR" ]]; then
    echo "Web API jar not found. Run './build-all.sh package' first."
    exit 1
fi

java -jar "$JAR"
