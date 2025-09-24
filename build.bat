@echo off
set JAVA_HOME=C:\Program Files\Java\jdk-21
set PATH=%JAVA_HOME%\bin;%PATH%
set JAVAFX_HOME=C:\javafx-sdk-21.0.7\lib

if not exist "bin" mkdir bin

:: Compile Java files
javac -d bin ^
      --module-path "%JAVAFX_HOME%" ^
      --add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
      -sourcepath src ^
      src/module-info.java ^
      src/com/sports/Main.java ^
      src/com/sports/controller/*.java ^
      src/com/sports/model/*.java ^
      src/com/sports/dao/*.java

:: Copy FXML and resource files
xcopy /s /y "src\com\sports\view\*.fxml" "bin\com\sports\view\"
xcopy /s /y "src\com\sports\view\*.css" "bin\com\sports\view\" 2>nul
xcopy /s /y "src\com\sports\view\images\*.*" "bin\com\sports\view\images\" 2>nul

echo Build completed.
pause 