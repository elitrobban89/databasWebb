# databasWebb: MySQL och Spring Boot i EN container.
#
# Grunden är den officiella mysql-imagen, samma som i kursen. Dess docker-entrypoint.sh gör
# allt som `docker run mysql` gör: initierar datakatalogen, sätter lösenord, skapar användaren
# och kör varje .sql/.sh i /docker-entrypoint-initdb.d i namnordning. Java läggs till ovanpå.
#
# Ingen volym: databasen byggs på nytt från SQL-skripten varje gång containern startar.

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

# --- 2. MySQL + Java -------------------------------------------------------------------
FROM mysql:${MYSQL_TAG}
ARG MYSQL_TAG
ENV MYSQL_IMAGE=mysql:${MYSQL_TAG}

# Java-runtime från Temurins officiella image (mysql-imagen bygger på Oracle Linux, glibc)
ENV JAVA_HOME=/opt/java/openjdk
ENV PATH="${JAVA_HOME}/bin:${PATH}"
COPY --from=eclipse-temurin:27-jre /opt/java/openjdk /opt/java/openjdk
# CDS-arkiv: kortare JVM-start på Renders snåla CPU
RUN java -Xshare:dump > /dev/null

# MySQL-inställningar för 512 MB minne (Renders gratisplan)
COPY docker/mysql-liten.cnf /etc/mysql/conf.d/mysql-liten.cnf

# Körs av mysql-imagens entrypoint vid första starten, i namnordning:
# 00 ger appens användare rättigheter, 01 bygger bilverkstad, 02 bygger vetclinic
COPY docker/00-anvandare.sh /docker-entrypoint-initdb.d/
COPY src/main/resources/db/*.sql /docker-entrypoint-initdb.d/
# 644: en körbar .sh körs som eget program, en icke körbar källas in och får docker_process_sql
RUN chmod 644 /docker-entrypoint-initdb.d/*

COPY docker/start.sh /usr/local/bin/start.sh
RUN chmod +x /usr/local/bin/start.sh

WORKDIR /app
COPY --from=build /app/target/databaswebb.jar app.jar

ENV TZ=Europe/Stockholm
EXPOSE 8080
ENTRYPOINT ["/usr/local/bin/start.sh"]
