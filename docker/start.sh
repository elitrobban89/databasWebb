#!/bin/bash
# Startar MySQL och appen i samma container.
#
# Lösenorden slumpas vid varje start och finns bara i containerns minne: databasen byggs om
# från SQL-skripten varje gång, så det finns inget att logga in på i efterhand.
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
# byggs om. Då hoppar entrypointen över initieringen och de nya lösenorden passar inte. Töm den,
# så att databasen alltid byggs från SQL-skripten.
find /var/lib/mysql -mindepth 1 -delete

# 1. MySQL via den officiella entrypointen (initdb-skripten körs innan servern tar emot anslutningar)
docker-entrypoint.sh mysqld &
mysql_pid=$!

# 2. Appen startar direkt. Den väntar inte på databasen: sidorna visar "databasen startar"
#    tills MySQL svarar, och Render ser en öppen port i tid.
#    Appen kör som användaren mysql, inte root (gosu följer med mysql-imagen).
gosu mysql java -XX:TieredStopAtLevel=1 -XX:+UseSerialGC -Xss512k \
     -Xmx200m -XX:MaxMetaspaceSize=128m -XX:ReservedCodeCacheSize=32m \
     -Duser.timezone=Europe/Stockholm \
     -jar /app/app.jar &
java_pid=$!

# Stoppa båda när containern stoppas
trap 'kill -TERM "$java_pid" "$mysql_pid" 2>/dev/null; wait' TERM INT

# Dör den ena processen avslutas containern, så att Render startar om den
status=0
wait -n "$mysql_pid" "$java_pid" || status=$?
kill -TERM "$java_pid" "$mysql_pid" 2>/dev/null || true
wait || true
exit "$status"
