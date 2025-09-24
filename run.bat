@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%
set JAVAFX_HOME=C:\javafx-sdk-21.0.7\lib

java --module-path "%JAVAFX_HOME%" ^
     --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
     -cp "bin;lib/*" ^
     --enable-preview ^
     com.sports.Main

pause 