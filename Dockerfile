# ① Java 17 실행 환경 (pom.xml의 java.version = 17)
FROM eclipse-temurin:17-jre

WORKDIR /app

# ② 빌드한 jar 복사 (artifactId-version.jar)
COPY target/study3-0.0.1-SNAPSHOT.jar app.jar

# ③ 한글 깨짐 방지, 시간대
ENV JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8"
ENV TZ=Asia/Seoul

# ④ application.properties의 server.port
EXPOSE 9292

# ⑤ 컨테이너 시작 시 실행할 명령
ENTRYPOINT ["java", "-jar", "/app/app.jar"]