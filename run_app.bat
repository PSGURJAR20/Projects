@echo off
echo Compiling the Project...
javac -cp ".;mysql-connector-j-8.3.0.jar" *.java

echo Running the App...
echo ===================================
java -cp ".;mysql-connector-j-8.3.0.jar" ExpenseTrackerApp
pause
