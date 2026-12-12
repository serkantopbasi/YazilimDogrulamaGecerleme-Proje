# Aşama 1: derle ve çalışma zamanı bağımlılıklarını topla (testler atlanır, CI'da zaten koşuldu)
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -q -Dmaven.test.skip=true package dependency:copy-dependencies -DincludeScope=runtime

# Aşama 2: küçük çalışma imajı
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/classes ./classes
COPY --from=build /app/target/dependency ./lib
# Render PORT değişkenini kendisi verir; yerelde varsayılan 8080
ENV PORT=8080
EXPOSE 8080
CMD ["java", "-cp", "classes:lib/*", "com.yazilimdogrulama.Main"]
