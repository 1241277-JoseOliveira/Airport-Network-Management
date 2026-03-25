#!/usr/bin/env bash
#REM set the class path,
#REM assumes the build was executed with maven copy-dependencies

if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
else
    SEP=":"
fi

export BASE_CP="exemplo.app.user.console/target/exemplo.app.user.console-1.4.0-SNAPSHOT.jar${SEP}exemplo.app.user.console/target/dependency/*"

java -cp "$BASE_CP" eapli.exemplo.app.user.console.ExemploUserApp