#!/usr/bin/env bash
#REM set the class path,
#REM assumes the build was executed with maven copy-dependencies

if [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" || "$OSTYPE" == "win32" ]]; then
    SEP=";"
else
    SEP=":"
fi

export BASE_CP="exemplo.app.tcp.pilot.console/target/exemplo.app.tcp.pilot.console-1.4.0-SNAPSHOT.jar${SEP}exemplo.app.tcp.pilot.console/target/dependency/*"

java -cp "$BASE_CP" eapli.exemplo.tcppilot.app.PilotApp
