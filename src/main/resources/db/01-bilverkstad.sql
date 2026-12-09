-- Bilverkstaden (Inlämningsuppgift 3). Kopia av sql/create.sql i repot elitrobban89/bilverkstad.
-- Körs av mysql-imagens docker-entrypoint vid containerstart, och av knappen "Återställ demodata".
--
-- Två ändringar mot inlämningen, bara i webbversionen:
--   * bokning gäller en BIL (regnr, tid_id) i stället för en ägare, så att schemat kan visa
--     bilmodell och regnummer. Ägaren nås via bil.agare_id, så den lagras inte två gånger.
--   * verkstadstid har ett grundpris (pris). Priset för en viss bil räknas fram i appen.

DROP DATABASE IF EXISTS bilverkstad;
CREATE DATABASE bilverkstad;
USE bilverkstad;

CREATE TABLE mekaniker (
                       mekaniker_id INT AUTO_INCREMENT PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20)
);

CREATE TABLE verkstadstid (
                           tid_id INT AUTO_INCREMENT PRIMARY KEY,
                           namn     VARCHAR(100) NOT NULL,
                           veckodag VARCHAR(10) NOT NULL CHECK (veckodag IN ('MANDAG','TISDAG','ONSDAG','TORSDAG','FREDAG','LORDAG','SONDAG')),
                           starttid TIME NOT NULL,
                           max_bilar INT NOT NULL CHECK (max_bilar > 0),
                           pris     DECIMAL(10,2) NOT NULL DEFAULT 0 CHECK (pris >= 0),  -- grundpris i kr (webbversionen)
                           mekaniker_id INT NOT NULL,
                           FOREIGN KEY (mekaniker_id) REFERENCES mekaniker(mekaniker_id)
);

CREATE TABLE agare (
                       agare_id INT AUTO_INCREMENT PRIMARY KEY,
                       namn     VARCHAR(100) NOT NULL,
                       telefon  VARCHAR(20),
                       mejl     VARCHAR(100) UNIQUE
);

CREATE TABLE bilmodell (
                           modell_id INT AUTO_INCREMENT PRIMARY KEY,
                           marke     VARCHAR(50) NOT NULL,
                           modell    VARCHAR(50) NOT NULL,
                           motorbeteckning VARCHAR(30) NOT NULL,
                           drivmedel VARCHAR(12) NOT NULL CHECK (drivmedel IN ('BENSIN', 'DIESEL', 'HYBRID', 'LADDHYBRID', 'EL')),
                           UNIQUE (marke, modell, motorbeteckning)
);

CREATE TABLE bil (
                     regnr     VARCHAR(10) PRIMARY KEY,
                     modell_id INT NOT NULL,
                     agare_id  INT NOT NULL,
                     arsmodell INT,
                     FOREIGN KEY (modell_id) REFERENCES bilmodell(modell_id),
                     FOREIGN KEY (agare_id)  REFERENCES agare(agare_id)
);

-- Kopplingstabellen: en bil bokad på en verkstadstid. Samma bil kan inte bokas två gånger på samma tid.
CREATE TABLE bokning
(
    regnr  VARCHAR(10) NOT NULL,
    tid_id INT NOT NULL,
    CONSTRAINT pk_bokning PRIMARY KEY (regnr, tid_id),
    CONSTRAINT fk_bokning_on_bil FOREIGN KEY (regnr) REFERENCES bil (regnr),
    CONSTRAINT fk_bokning_on_verkstadstid FOREIGN KEY (tid_id) REFERENCES verkstadstid (tid_id)
);

CREATE TABLE servicetyp (
                            servicetyp_id INT AUTO_INCREMENT PRIMARY KEY,
                            namn          VARCHAR(50) NOT NULL UNIQUE,
                            innehall      VARCHAR(500),
                            pris          DECIMAL(10,2) NOT NULL CHECK (pris >= 0)
);

CREATE TABLE servicebesok (
                              besok_id       INT AUTO_INCREMENT PRIMARY KEY,
                              regnr          VARCHAR(10) NOT NULL,
                              servicetyp_id  INT NOT NULL,
                              datum          DATE NOT NULL,
                              matarstallning INT,
                              pris           DECIMAL(10,2) NOT NULL CHECK (pris >= 0),
                              FOREIGN KEY (regnr)         REFERENCES bil(regnr),
                              FOREIGN KEY (servicetyp_id) REFERENCES servicetyp(servicetyp_id)
);

-- Testdata för de gamla tabellerna
INSERT INTO agare (namn, telefon, mejl) VALUES ('Anna Svensson', '070-123 45 67', 'anna@exempel.se');
INSERT INTO agare (namn, telefon, mejl) VALUES ('Erik Holm', '073-987 65 43', 'erik@exempel.se');
-- Sofia äger flera bilar
INSERT INTO agare (namn, telefon, mejl) VALUES ('Sofia Lindqvist', '076-555 12 34', 'sofia@exempel.se');

INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V70', 'D4', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Toyota', 'Corolla', '1.8 Hybrid', 'HYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'S90', 'B5', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V90', 'T4', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX60', 'P6', 'EL');
-- Samma modell, annan variant: V90 finns även som laddhybrid
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V90', 'T8 Recharge', 'LADDHYBRID');
-- Fler Volvomodeller, så att samma modell finns med olika drivmedel
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'T4', 'BENSIN');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'T5 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC40', 'P8 Recharge', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'C40', 'P8 Recharge', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC60', 'D4', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC60', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC90', 'D5', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'XC90', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V60', 'T6 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'S60', 'T8 Recharge', 'LADDHYBRID');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'V40', 'D2', 'DIESEL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX30', 'Single Motor', 'EL');
INSERT INTO bilmodell (marke, modell, motorbeteckning, drivmedel) VALUES ('Volvo', 'EX90', 'Twin Motor', 'EL');

INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('ABC123', 1, 1, 2015);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('DEF456', 2, 2, 2019);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('SOF90S', 3, 3, 2022);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('KLR42V', 4, 3, 2020);
INSERT INTO bil (regnr, modell_id, agare_id, arsmodell) VALUES ('ELX60E', 5, 3, 2026);

INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Basservice', 'Oljebyte, oljefilter, luftfilter, kontroll av bromsar och däck', 5000);
INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Underhållsservice', 'Basservice plus tändstift, kupéfilter och bromsvätska', 8500);
INSERT INTO servicetyp (namn, innehall, pris)
VALUES ('Elbilsservice', 'Kontroll av batteri och laddsystem, bromsar, däck, kupéfilter och programuppdatering', 5000);

-- Tidigare besök. Läggs sist, eftersom ett besök pekar på både bil och servicetyp.
-- EX60:n har varit inne på elbilsservice.
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('ELX60E', 3, DATE '2026-10-15', 1200, 5000);
-- V90:n: basservicen 2024 kostade 4 800 kr, eftersom priset var lägre då
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('KLR42V', 1, DATE '2024-06-12', 6100, 4800);
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('KLR42V', 2, DATE '2025-06-18', 7400, 8500);
-- S90:n
INSERT INTO servicebesok (regnr, servicetyp_id, datum, matarstallning, pris)
VALUES ('SOF90S', 1, DATE '2025-03-10', 3300, 5000);


-- Testdata för mekaniker och verkstadstider
-- Mekaniker. Lisa (id 3) har inga verkstadstider.
INSERT INTO mekaniker (namn, telefon) VALUES ('Johan Berg', '070-111 22 33');
INSERT INTO mekaniker (namn, telefon) VALUES ('Maria Ek', '072-444 55 66');
INSERT INTO mekaniker (namn, telefon) VALUES ('Lisa Nord', '076-777 88 99');

-- Verkstadstider. Tre på måndag, så sorteringen på starttid syns.
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Däckbyte', 'MANDAG', '13:00:00', 6, 600, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Oljebyte', 'MANDAG', '08:00:00', 4, 1500, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Basservice', 'ONSDAG', '09:00:00', 3, 4200, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Bromskontroll', 'FREDAG', '10:30:00', 2, 800, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Hjulinställning', 'MANDAG', '10:00:00', 3, 1200, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Däckbyte', 'TISDAG', '08:00:00', 6, 600, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('AC-service', 'TISDAG', '13:00:00', 2, 1400, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Elbilsservice', 'TISDAG', '10:00:00', 2, 4000, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Felsökning', 'ONSDAG', '13:00:00', 2, 1100, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Oljebyte', 'TORSDAG', '08:00:00', 4, 1500, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Bromsbyte', 'TORSDAG', '11:00:00', 2, 3200, 2);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Underhållsservice', 'TORSDAG', '13:30:00', 3, 7000, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Däckbyte', 'FREDAG', '08:00:00', 6, 600, 1);
INSERT INTO verkstadstid (namn, veckodag, starttid, max_bilar, pris, mekaniker_id) VALUES ('Besiktningskontroll', 'LORDAG', '10:00:00', 4, 900, 1);

-- Bokningar (VG). Läggs sist, eftersom en bokning pekar på både en bil och en verkstadstid.
-- Däckbytet på måndag (tid 1) har tre bokningar, så "antal bokningar per tid" visar skillnad.
-- Sofia (ägare 3) har tre bilar och bokar in var och en på en egen tid.
INSERT INTO bokning (regnr, tid_id) VALUES ('ABC123', 1);  -- Annas V70:     Däckbyte, måndag 13:00
INSERT INTO bokning (regnr, tid_id) VALUES ('ABC123', 2);  -- Annas V70:     Oljebyte, måndag 08:00
INSERT INTO bokning (regnr, tid_id) VALUES ('DEF456', 1);  -- Eriks Corolla: Däckbyte, måndag 13:00
INSERT INTO bokning (regnr, tid_id) VALUES ('DEF456', 4);  -- Eriks Corolla: Bromskontroll, fredag 10:30
INSERT INTO bokning (regnr, tid_id) VALUES ('KLR42V', 1);  -- Sofias V90:    Däckbyte, måndag 13:00
INSERT INTO bokning (regnr, tid_id) VALUES ('SOF90S', 3);  -- Sofias S90:    Basservice, onsdag 09:00
INSERT INTO bokning (regnr, tid_id) VALUES ('ELX60E', 8);  -- Sofias EX60:   Elbilsservice, tisdag 10:00
