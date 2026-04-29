FROM eclipse-temurin:8-jre-alpine

WORKDIR /app

COPY target/inquiry-system-api-1.0.0.jar app.jar

EXPOSE 8003

ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8
ENV LC_ALL=C.UTF-8
ENV DB_HOST=mysql
ENV DB_PORT=3306
ENV DB_USERNAME=manusai
ENV DB_PASSWORD=manus@2024!!
ENV REDIS_HOST=redis
ENV REDIS_PORT=6379
ENV REDIS_DB=7

ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-Dsun.jnu.encoding=UTF-8", "-jar", "app.jar", "--spring.profiles.active=dev"]
