-- Veterinärkliniken (Inlämningsuppgift 2). Bygger på sql/vetclinic.sql och sql/del_d.sql i
-- repot Inl-mningsuppgift-2: samma tabeller, data och CHECK, och samma steg i Del D där arten
-- flyttas till en egen tabell. Det som är borttaget är uppgift 5 (satser som MEDVETET bryter mot
-- reglerna och avbryter ett skript) och kontrollfrågorna (SELECT/SHOW).

DROP DATABASE IF EXISTS vetclinic;
CREATE DATABASE vetclinic;
USE vetclinic;

-- Ägare: varje ägare lagras en gång, telefonnumret är unikt
CREATE TABLE owner(
    owner_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE
);

-- Djur: varje djur tillhör en ägare (arten blir en egen tabell i Del D nedan)
CREATE TABLE pet(
    pet_id INT AUTO_INCREMENT PRIMARY KEY,
    owner_id INT NOT NULL,
    name VARCHAR(50) NOT NULL,
    species VARCHAR(30) NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES owner(owner_id)
);

-- Besök: varje besök gäller ett djur
CREATE TABLE visit(
    visit_id INT AUTO_INCREMENT PRIMARY KEY,
    pet_id INT NOT NULL,
    visit_date DATE NOT NULL,
    diagnosis VARCHAR(100) NOT NULL,
    fee DECIMAL(8,2) NOT NULL,
    FOREIGN KEY (pet_id) REFERENCES pet(pet_id)
);

INSERT INTO owner (name, phone) VALUES
    ('Anna Berg', '070-111 11 11'),
    ('Erik Holm', '070-222 22 22'),
    ('Sara Lind', '070-333 33 33'),
    ('Robert Andersson', '0739 99 99 99');

INSERT INTO pet (owner_id, name, species) VALUES
    (1, 'Rex',   'Hund'),
    (1, 'Misse', 'Katt'),
    (2, 'Bella', 'Hund'),
    (3, 'Pelle', 'Kanin'),
    (4, 'Gekko', 'Kronbärande gecko');

INSERT INTO visit (pet_id, visit_date, diagnosis, fee) VALUES
    (1, '2026-01-10', 'Vaccination',      450),
    (1, '2026-03-02', 'Klokklippning',    150),
    (2, '2026-02-14', 'Öroninflammation', 600),
    (3, '2026-01-20', 'Hälta',            800),
    (3, '2026-04-05', 'Kontroll',         300),
    (4, '2026-02-28', 'Tandkontroll',     350);

-- Uppgift 4: avgiften får inte vara negativ
ALTER TABLE visit
    ADD CONSTRAINT chk_visit_fee CHECK (fee >= 0);

-- Del D, uppgift 9: arten blir en egen tabell och pet får en främmande nyckel till den
CREATE TABLE species(
    species_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) NOT NULL UNIQUE
);

INSERT INTO species (name)
    SELECT DISTINCT species FROM pet;

ALTER TABLE pet
    ADD COLUMN species_id INT;

UPDATE pet
    JOIN species ON pet.species = species.name
SET pet.species_id = species.species_id;

ALTER TABLE pet
    MODIFY species_id INT NOT NULL,
    ADD FOREIGN KEY (species_id) REFERENCES species(species_id),
    DROP COLUMN species;
