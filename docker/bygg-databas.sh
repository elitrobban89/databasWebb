#!/bin/bash
# Körs när imagen byggs: låter mysql-imagens egen entrypoint bygga databasen från SQL-skripten
# en gång, i mappen /opt/mysql-mall. Vid start kopieras mallen, vilket går på sekunder. Att bygga
# databasen vid varje start tog minuter på Renders gratisplan (0,1 processorkärna).
set -euo pipefail

MALL=/opt/mysql-mall
# Gäller bara under bygget: docker/start.sh byter alla lösenord innan MySQL tar emot anslutningar.
export MYSQL_ROOT_PASSWORD=bygge MYSQL_USER=databaswebb MYSQL_PASSWORD=bygge

mkdir -p "$MALL" && chown mysql:mysql "$MALL"
docker-entrypoint.sh mysqld --datadir="$MALL" &
pid=$!
export MYSQL_PWD=bygge      # först nu: entrypointen loggar själv in utan lösenord i början

# Under initieringen lyssnar MySQL inte på TCP, så svaret här kommer från den färdiga servern
until mysqladmin --protocol=tcp -h127.0.0.1 -uroot ping --silent 2>/dev/null; do
  kill -0 "$pid"      # dog MySQL ska bygget falla, inte vänta för alltid
  sleep 1
done
antal=$(mysql --protocol=tcp -h127.0.0.1 -uroot -N -e \
  "SELECT COUNT(*) FROM information_schema.TABLES WHERE TABLE_SCHEMA IN ('bilverkstad', 'vetclinic')")
echo "Databaserna är byggda: $antal tabeller"
[ "$antal" -ge 12 ]
mysqladmin --protocol=tcp -h127.0.0.1 -uroot shutdown
wait "$pid"
