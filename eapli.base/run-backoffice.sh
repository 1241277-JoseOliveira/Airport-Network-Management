#!/usr/bin/env bash
#REM set the class path,
#REM assumes the build was executed with maven copy-dependencies

if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
else
    SEP=":"
fi

export BASE_CP="exemplo.app.backoffice.console/target/exemplo.app.backoffice.console-1.4.0-SNAPSHOT.jar${SEP}exemplo.app.backoffice.console/target/dependency/*"

java -cp "$BASE_CP" eapli.exemplo.app.backoffice.console.ExemploBackoffice