@echo off
chcp 65001 > nul
cd /d "D:\project\java\utils\CodeCollector"

echo Сборка проекта...
call mvn clean compile package -q

echo Запуск приложения...
"C:\Users\mrk\.jdks\graalvm-jdk-21.0.8\bin\javaw.exe" -cp "target\CodeCollector-1.0-SNAPSHOT.jar" mrk.CodeCollectorApp

pause