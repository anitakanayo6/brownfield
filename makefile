
help:
	@echo ""
	@echo "Robot Worlds Make Commands"
	@echo "=========================="
	@echo "make build        Compile the project"
	@echo "make clean        Clean build files"
	@echo "make test         Run all tests"
	@echo "make reference    Run reference server"
	@echo "make unit         Run all unit tests"
	@echo "make acceptance   Run all acceptance tests"
	@echo "make launch       Run LaunchRobotTests"
	@echo "make look         Run LookTests"
	@echo "make state        Run GetTheStateofARobot"
	@echo "make verify       Build and run all verification tests"
	@echo "make package      Build executable JAR"
	@echo "make run          Start the Robot Worlds server"
	@echo ""

build:
	mvn clean compile

clean:
	mvn clean

test:
	mvn test

verify:
	mvn clean verify

package:
	mvn clean package

run:
	mvn exec:java -Dexec.mainClass="za.co.wethinkcode.robots.server.Server"

unit:
	mvn test -Dtest="**/*Test"

acceptance:
	mvn test -Dtest=LaunchRobotTests,LookTests,GetTheStateOfARobot

launch:
	mvn test -Dtest=LaunchRobotTests

look:
	mvn test -Dtest=LookTests

state:
	mvn test -Dtest=GetTheStateOfARobot


reference:
	java -jar .libs/reference-server-0.1.0.jar