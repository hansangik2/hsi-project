
# 1. Maven과 Java 21로 프로젝트 빌드
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Maven 설정과 소스코드 복사
COPY pom.xml .
COPY src ./src

# 실행할 JAR 파일 생성
RUN mvn -B -DskipTests package

# 2. Java 21 환경에서 애플리케이션 실행
FROM eclipse-temurin:21-jre

WORKDIR /app

# 앞 단계에서 생성한 JAR 파일 복사
COPY --from=build /app/target/*.jar app.jar

# Spring Boot 내부 포트
EXPOSE 8080

# 컨테이너 실행 시 Spring Boot 시작
ENTRYPOINT ["java", "-jar", "app.jar"]
