# databasWebb

**Live:** [elitrobban.se/databasprojekt](https://elitrobban.se/databasprojekt/) · appen direkt: [databaswebb.onrender.com](https://databaswebb.onrender.com/)

Två databasprojekt från kursen *Utveckling mot databaser* (ITHS) som en interaktiv webbapp: **bilverkstaden** (Inlämningsuppgift 3) och **veterinärkliniken** (Inlämningsuppgift 2). Allt besökaren gör ändrar i en riktig MySQL-databas, och bryter man mot en regel stoppar databasen det och sidan visar varför.

## Docker

MySQL och appen körs i **en** Docker-container, byggd på den officiella `mysql`-imagen (samma som i kursen):

```
┌──────────── Docker-container (mysql:9.7.4 + Java 27) ────────────┐
│                                                                   │
│  när imagen byggs: docker-entrypoint.sh kör initdb-skripten       │
│        │                   00-anvandare.sh   (rättigheter)        │
│        │                   01-bilverkstad.sql                     │
│        │                   02-vetclinic.sql                       │
│        ▼                                                          │
│     MySQL (127.0.0.1:3306) ◄──── JDBC ──── Spring Boot (:8080) ◄──┼── webbläsaren
│                                                                   │
└───────────────────────────────────────────────────────────────────┘
```

- **Databasen ligger färdigbyggd i imagen:** `docker/bygg-databas.sh` låter mysql-imagens entrypoint köra SQL-skripten när imagen byggs, och varje start kopierar fram den färdiga databasen. Därför är allt besökare ändrar tillfälligt. Knappen *Återställ demodata* kör samma skript igen.
- **Snabbt uppvaknande:** Renders gratisplan har 0,1 processorkärna och somnar efter en kvart. Med färdig databas och Javas startcache (`app.aot`, inspelad i bygget) svarar appen efter 48 sekunder i stället för 155 (uppmätt lokalt med samma resurser 2026-12-19). Sidan på elitrobban.se visar "Databasen vaknar …" så länge.
- **Inga riktiga lösenord i repot:** `docker/start.sh` slumpar root- och applösenord vid varje start och byter ut bygglösenordet innan MySQL tar emot anslutningar. MySQL lyssnar bara på `127.0.0.1` inne i containern.
- **512 MB:** MySQL är nedbantad i `docker/mysql-liten.cnf` (ingen performance_schema, liten buffertpool, ingen binlogg) så att MySQL och JVM:en ryms i Renders gratisplan.
- Appen startar parallellt med MySQL och visar "MySQL startar …" tills databasen svarar. `/halsa` svarar 200 först när MySQL är redo.

### Kör lokalt

```bash
docker compose up --build                       # http://localhost:8080
docker exec -it databaswebb mysql bilverkstad   # SQL-prompt mot databasen i containern
```

## Vad appen kan

**Uppstartsskärmen** (`splash.js`) visas en gång per flik på startsidan: Docker-valen bär de två databaserna, och raderna visar Java-, Spring Boot-, Hibernate- och MySQL-versionen samt antal rader och tabeller. Allt läses live ur `GET /api/system`. Visa den igen med `?splash=1`.

**🔧 Bilverkstaden** (`bilverkstad`): mekaniker, verkstadstider, ägare och bilar. Det är bilen som bokas: kopplingstabellen `bokning` har (`regnr`, `tid_id`) och sköts med `@ManyToMany` + `@JoinTable` från `Bil`. I inlämningen bokades ägaren; webbversionen ändrar det så att schemat kan visa bilmodell och regnummer, och `verkstadstid` har fått ett grundpris.
- veckoschema per dag (`findByVeckodag` med JPQL) med beläggning bokade/`max_bilar`
- boka in och avboka bilar, med pris per bil: grundpris × storlek × drivmedel (`Prislista`)
- listan över bilar visar bara dem som tjänsten passar (`Verkstadstid.passar`): elbilsservice är bara för elbilar, och oljebyte, basservice och underhållsservice bara för bilar med förbränningsmotor. Hybrider och laddhybrider räknas dit
- registrera bil, ny ägare, ny verkstadstid, ta bort tid, bil eller ägare
- de fem SQL-frågorna från inlämningen körs live: WHERE/ORDER BY, JOIN, GROUP BY, LEFT JOIN, antal bokningar per tid, plus en sjätte: vem har bokat vad (JOIN över fem tabeller)

**🐾 Veterinärkliniken** (`vetclinic`): ägare, djur, besök och arter (normaliserad, artabellen från Del D).
- nytt besök, ny ägare, nytt djur, ta bort besök
- **transaktion** (uppgift 6): ny ägare + flytta djur, med COMMIT, eller ROLLBACK om man kryssar i "Avbryt efter INSERT"
- **säker sökning** (uppgift 8): `PreparedStatement` med `?`, prova `' OR '1'='1`
- fyra SQL-frågor live: JOIN över tre tabeller, LEFT JOIN + GROUP BY, COALESCE, IS NULL

**Regler som databasen stoppar** (MySQL:s felkod översätts till svenska i `DatabasFel`):

| Försök | Regel |
|---|---|
| regnummer som redan finns | `PRIMARY KEY` (1062) |
| mejl/telefon som redan finns | `UNIQUE` (1062) |
| verkstadstid med 0 platser eller negativt pris, besök med negativ avgift | `CHECK` (3819) |
| ta bort en tid med bokningar, en ägare med bil, en bil med servicehistorik | `FOREIGN KEY` (1451) |
| för lång text | `VARCHAR` (1406) |
| boka en full tid, oljebyte, basservice eller underhållsservice på en elbil, elbilsservice på en bil som inte är en elbil | appen själv |

## Teknik

| | |
|---|---|
| Databas | MySQL 9.7 LTS i Docker (officiella `mysql`-imagen) |
| Språk | Java 27 |
| Ramverk | Spring Boot 4.2.1 (Web MVC, Data JPA), Thymeleaf |
| ORM | JPA med Hibernate (`EntityManager`, JPQL), JDBC för SQL-frågorna |
| Drift | Render, Docker-tjänst (`render.yaml`), visas i en iframe på elitrobban.se |

## Filer

```
Dockerfile                    bygger jar-filen, lägger Java på mysql-imagen
docker/start.sh               slumpar lösenord, startar MySQL och appen
docker/bygg-databas.sh        bygger databasen när imagen byggs
docker/java-flaggor           JVM-flaggorna, lika när startcachen spelas in och när appen körs
docker/00-anvandare.sh        initdb: appens användare får rättigheter på båda databaserna
docker/mysql-liten.cnf        MySQL-inställningar för 512 MB
docker-compose.yml            kör containern lokalt
render.yaml                   Render Blueprint
src/main/resources/db/        01-bilverkstad.sql (create.sql från Inl 3), 02-vetclinic.sql (Inl 2 + Del D)
src/main/java/se/databaser/
  bilverkstad/                Mekaniker, Verkstadstid, Agare, VerkstadService, BilverkstadController
  vetclinic/                  Owner, Pet, Species, Visit, KlinikService, KlinikController
  system/                     SQL-körning, felöversättning, återställning, Docker-panelen, säkerhetshuvuden, /api/system
src/main/resources/static/splash.js  uppstartsskärmen
wordpress/databaser-sida.html Anpassad HTML-block för elitrobban.se/databasprojekt
wordpress/projektkort.html    Anpassad HTML-block med projektkorten i sidfoten på elitrobban.se
```

**Projektkorten i 3D** (2026-12-20, `wordpress/projektkort.html`): korten är tjocka plattor som lutar efter muspekaren, och märkena visar den viktigaste tekniken i varje projekt, läst ur projektens egen kod. Docker står bara på Databaser och Dokumentläsaren. AI Bilrådgivning, EVLadd och Bränslekostnad visar sedan 2026-12-22 även vektorsök, chatbot och en rad mindre taggar; vektordatabasen bor i CarAdvice och de andra två söker i den. Utan skript ligger korten plana. Filen klistras in i WordPress för hand.

## Ursprung

- Bilverkstaden: Inlämningsuppgift 3 (bilverkstad)
- Veterinärkliniken: Inlämningsuppgift 2 (vetclinic)

Webbversionen (Spring Boot, sidor och Docker-uppsättningen) är skriven med hjälp av Claude Code.
