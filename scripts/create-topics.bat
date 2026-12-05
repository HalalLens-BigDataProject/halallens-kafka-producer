
@echo off

set KAFKA_HOME=C:\kafka
set BOOTSTRAP_SERVER=localhost:9092

echo Creating HalalLens Kafka topics...

call "%KAFKA_HOME%\bin\windows\kafka-topics.bat" --create --if-not-exists --topic products-raw --bootstrap-server %BOOTSTRAP_SERVER% --partitions 1 --replication-factor 1

call "%KAFKA_HOME%\bin\windows\kafka-topics.bat" --create --if-not-exists --topic scan-requests --bootstrap-server %BOOTSTRAP_SERVER% --partitions 1 --replication-factor 1

call "%KAFKA_HOME%\bin\windows\kafka-topics.bat" --create --if-not-exists --topic products-clean --bootstrap-server %BOOTSTRAP_SERVER% --partitions 1 --replication-factor 1

call "%KAFKA_HOME%\bin\windows\kafka-topics.bat" --create --if-not-exists --topic products-classified --bootstrap-server %BOOTSTRAP_SERVER% --partitions 1 --replication-factor 1

echo.
echo Listing available Kafka topics...
echo.

call "%KAFKA_HOME%\bin\windows\kafka-topics.bat" --list --bootstrap-server %BOOTSTRAP_SERVER%

echo.
echo Script completed.
pause