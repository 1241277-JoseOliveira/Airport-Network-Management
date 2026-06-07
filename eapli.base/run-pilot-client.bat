@echo off
REM set the class path,
REM assumes the build was executed with maven copy-dependencies

set BASE_CP=exemplo.app.tcp.pilot.console\target\exemplo.app.tcp.pilot.console-1.4.0-SNAPSHOT.jar;exemplo.app.tcp.pilot.console\target\dependency\*;

REM call the java virtual machine
java -cp %BASE_CP% eapli.exemplo.tcppilot.app.PilotApp
