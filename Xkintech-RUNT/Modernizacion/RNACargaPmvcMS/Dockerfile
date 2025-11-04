FROM openjdk:17-jdk-alpine
ARG JAR_FILE=target/*.jar
RUN apk add --no-cache fontconfig ttf-dejavu
RUN apk add --no-cache fontconfig ttf-dejavu
COPY ${JAR_FILE} app.jar
ENTRYPOINT ["java","-jar","/app.jar"]