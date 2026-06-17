FROM ubuntu:22.04

RUN apt-get update && apt-get install -y openjdk-21-jdk

WORKDIR /app

COPY target/cbtcnms-EMSV1-0.1.jar /app/cbtcnms-EMSV1-0.1.jar

EXPOSE 9009

CMD ["java", "-jar", "cbtcnms-EMSV1-0.1.jar"]