# databasWebb: MySQL och Spring Boot i EN container.
#
# Grunden är den officiella mysql-imagen, samma som i kursen. Dess docker-entrypoint.sh gör
# allt som `docker run mysql` gör: initierar datakatalogen, sätter lösenord, skapar användaren
# och kör varje .sql/.sh i /docker-entrypoint-initdb.d i namnordning. Java läggs till ovanpå.
#
# Databasen byggs från SQL-skripten när imagen byggs, och varje start börjar om från den mallen.

# MySQL 9.7 är LTS (långtidsstöd). Innovation-versionerna (9.5, 26.x) slutar få stöd efter ett par månader.
ARG MYSQL_TAG=9.7.4

# --- 1. Bygg jar-filen ---------------------------------------------------------------
FROM eclipse-temurin:27-jdk AS build
WORKDIR /app
COPY pom.xml .
COPY .mvn ./.mvn
COPY mvnw .
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src ./src
RUN ./mvnw -B -q clean package -DskipTests
# Uppackad jar: krävs för Javas startcache
RUN java -Djarmode=tools -jar target/databaswebb.jar extract --destination target/app

# --- 2. MySQL + Java -------------------------------------------------------------------
FROM mysql:${MYSQL_TAG}
ARG MYSQL_TAG
ENV MYSQL_IMAGE=mysql:${MYSQL_TAG}

# Java-runtime från Temurins officiella image (mysql-imagen bygger på Oracle Linux, glibc)
ENV JAVA_HOME=/opt/java/openjdk
ENV PATH="${JAVA_HOME}/bin:${PATH}"
COPY --from=eclipse-temurin:27-jre /opt/java/openjdk /opt/java/openjdk
# MySQL-inställningar för 512 MB minne (Renders gratisplan)
COPY docker/mysql-liten.cnf /etc/mysql/conf.d/mysql-liten.cnf

# Körs av mysql-imagens entrypoint när databasen byggs, i namnordning:
# 00 ger appens användare rättigheter, 01 bygger bilverkstad, 02 bygger vetclinic
COPY docker/00-anvandare.sh /docker-entrypoint-initdb.d/
COPY src/main/resources/db/*.sql /docker-entrypoint-initdb.d/
# 644: en körbar .sh körs som eget program, en icke körbar källas in och får docker_process_sql
RUN chmod 644 /docker-entrypoint-initdb.d/*

COPY docker/bygg-databas.sh docker/start.sh /usr/local/bin/
RUN chmod +x /usr/local/bin/*.sh && bygg-databas.sh

WORKDIR /app
COPY docker/java-flaggor ./
COPY --from=build /app/target/app/lib ./lib
COPY --from=build /app/target/app/databaswebb.jar app.jar
# Startcachen: appen startas en gång och stängs när den är redo. Den behöver ingen databas för det.
RUN java @java-flaggor -XX:AOTCacheOutput=app.aot -Dspring.context.exit=onRefresh -jar app.jar && test -s app.aot

ENV TZ=Europe/Stockholm
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/start.sh"]
