#!/bin/bash
# Startar MySQL och appen i samma container.
#
# Databasen ligger färdigbyggd i imagen (docker/bygg-databas.sh) och kopieras fram vid varje start,
# så att alla börjar från SQL-skripten. Lösenorden slumpas vid varje start och finns bara i containern.
set -euo pipefail

slump() { head -c 32 /dev/urandom | base64 | tr -dc 'A-Za-z0-9'; }

export MYSQL_ROOT_PASSWORD="$(slump)"
export MYSQL_USER=databaswebb
export MYSQL_PASSWORD="$(slump)"

# Så att `docker exec -it databaswebb mysql` loggar in som appens användare. Filen finns bara
# i den här containern och försvinner med den.
printf '[client]\nuser=%s\npassword=%s\nhost=127.0.0.1\n' "$MYSQL_USER" "$MYSQL_PASSWORD" > /root/.my.cnf
chmod 600 /root/.my.cnf

# mysql-imagen gör /var/lib/mysql till en volym, och docker compose behåller den när containern
# byggs om. Töm den, så att databasen alltid börjar om från mallen.
find /var/lib/mysql -mindepth 1 -delete
cp -a /opt/mysql-mall/. /var/lib/mysql/

# MySQL kör filen innan den tar emot anslutningar: bygglösenorden gäller aldrig i drift.
nya_losenord=/run/nya-losenord.sql
( umask 077; cat > "$nya_losenord" <<SQL
ALTER USER 'root'@'localhost' IDENTIFIED BY '$MYSQL_ROOT_PASSWORD';
ALTER USER 'root'@'%' IDENTIFIED BY '$MYSQL_ROOT_PASSWORD';
ALTER USER '$MYSQL_USER'@'%' IDENTIFIED BY '$MYSQL_PASSWORD';
SQL
)
chown mysql:mysql "$nya_losenord"

# 1. MySQL via den officiella entrypointen. Databasen finns redan, så den startar direkt.
docker-entrypoint.sh mysqld --init-file="$nya_losenord" &
mysql_pid=$!

# 2. Appen startar direkt. Den väntar inte på databasen: sidorna visar "databasen startar"
#    tills MySQL svarar, och Render ser en öppen port i tid.
#    Appen kör som användaren mysql, inte root (gosu följer med mysql-imagen).
#    app.aot är Javas startcache, inspelad när imagen byggdes. Flaggorna ligger i java-flaggor,
#    för cachen gäller bara om appen startas med samma flaggor som vid inspelningen.
gosu mysql java @/app/java-flaggor -XX:AOTCache=/app/app.aot -jar /app/app.jar &
java_pid=$!

# Stoppa båda när containern stoppas
trap 'kill -TERM "$java_pid" "$mysql_pid" 2>/dev/null; wait' TERM INT

# Dör den ena processen avslutas containern, så att Render startar om den
status=0
wait -n "$mysql_pid" "$java_pid" || status=$?
kill -TERM "$java_pid" "$mysql_pid" 2>/dev/null || true
wait || true
exit "$status"
