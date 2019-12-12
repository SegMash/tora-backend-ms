@echo off
java -Dfile.encoding=UTF8 -Xss2m -Xms2g -Xmx4g -jar app\startup\target\tora-backend-ms-startup-1.0-SNAPSHOT.jar -Djava.library.path=. --spring.config.additional-location=file:helm\tora-backend-ms\resources\configs\
