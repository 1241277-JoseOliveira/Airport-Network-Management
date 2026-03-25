#!/usr/bin/env bash
#REM set the class path,
#REM assumes the build was executed with maven copy-dependencies

# Detect OS and set classpath separator
if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
else
    SEP=":"
fi

export BASE_CP="exemplo.app.bootstrap/target/exemplo.app.bootstrap-1.4.0-SNAPSHOT.jar${SEP}exemplo.app.bootstrap/target/dependency/*"

#REM call the java VM
java -cp "$BASE_CP" eapli.exemplo.app.bootstrap.ExemploBootstrap