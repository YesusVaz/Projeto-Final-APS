FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /src
COPY pom.xml ./
COPY backend/pom.xml backend/
COPY backend/src backend/src
RUN mvn -q -pl backend -DskipTests package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=/app \
 && cp backend/target/granja-backend-*.jar /app/

FROM eclipse-temurin:17-jre
RUN useradd --system --create-home --home-dir /home/granja granja \
 && mkdir /dados && chown granja /dados
WORKDIR /app
COPY --from=build /app /app
USER granja
ENV HOST=0.0.0.0 PORTA=8080 GRANJA_DB=/dados/granja.db
VOLUME /dados
EXPOSE 8080
CMD ["java", "-cp", "/app/*", "br.ufpb.aps.granja.Main"]
