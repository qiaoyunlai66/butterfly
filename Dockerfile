# Butterfly - Spring Boot 家庭信息管理系统
# 多阶段构建:先用 Maven 构建,再用 JRE 运行,镜像更小
FROM eclipse-temurin:21-jdk-jammy AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -q -o dependency:go-offline || ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q clean package -DskipTests

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/target/butterfly-0.0.1-SNAPSHOT.jar app.jar
# H2 数据库文件存到 /app/data,Render 挂载 disk 到这里实现持久化
RUN mkdir -p /app/data
ENV JAVA_OPTS="-Xmx400m -Xms200m"
ENV APP_SECRET_KEY=${APP_SECRET_KEY:-dev-secret-key-change-me-please-32bytes}
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar --server.port=${PORT:-8080}"]
