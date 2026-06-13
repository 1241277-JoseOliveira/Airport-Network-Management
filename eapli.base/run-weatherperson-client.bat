@echo off
REM set the class path,
REM assumes the build was executed with maven copy-dependencies

set BASE_CP=exemplo.app.tcp.weatherperson.console\target\exemplo.app.tcp.weatherperson.console-1.4.0-SNAPSHOT.jar;exemplo.app.tcp.weatherperson.console\target\dependency\*;

REM call the java virtual machine
java -cp %BASE_CP% eapli.exemplo.tcpweatherperson.app.WeatherPersonApp
