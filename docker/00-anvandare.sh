#!/bin/bash
# Körs av mysql-imagens docker-entrypoint (källas in, så docker_process_sql finns).
# Entrypointen har redan skapat användaren $MYSQL_USER. Här får den rättigheter på båda
# databaserna, så att appen kan läsa, skriva och återställa dem men inget annat.
mysql_note "Ger $MYSQL_USER rättigheter på bilverkstad och vetclinic"
docker_process_sql --database=mysql <<EOSQL
GRANT ALL PRIVILEGES ON bilverkstad.* TO '$MYSQL_USER'@'%';
GRANT ALL PRIVILEGES ON vetclinic.* TO '$MYSQL_USER'@'%';
EOSQL
