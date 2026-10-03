#!/bin/sh
./gradlew clean build
java -jar ./app/build/libs/app.jar "$@"