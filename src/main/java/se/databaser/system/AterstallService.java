package se.databaser.system;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

/**
 * "Återställ demodata": kör samma två SQL-skript som containern kör vid start. Skripten byter
 * databas med USE, så de körs på en egen anslutning utanför poolen och påverkar inte appens.
 */
@Service
public class AterstallService {

    private static final Duration SPARR = Duration.ofSeconds(20);

    private final DriverManagerDataSource egenAnslutning;
    private Instant senast = Instant.EPOCH;

    public AterstallService(@Value("${spring.datasource.url}") String url,
                            @Value("${spring.datasource.username}") String anvandare,
                            @Value("${spring.datasource.password}") String losenord) {
        this.egenAnslutning = new DriverManagerDataSource(url, anvandare, losenord);
    }

    public synchronized String aterstall() {
        if (Duration.between(senast, Instant.now()).compareTo(SPARR) < 0) {
            throw new Regelbrott("Databasen återställdes nyss. Vänta en stund och försök igen.");
        }
        ResourceDatabasePopulator skript = new ResourceDatabasePopulator(
                new ClassPathResource("db/01-bilverkstad.sql"),
                new ClassPathResource("db/02-vetclinic.sql"));
        skript.setSqlScriptEncoding("UTF-8");
        skript.execute(egenAnslutning);
        senast = Instant.now();
        return "Databaserna är återställda: 01-bilverkstad.sql och 02-vetclinic.sql kördes på nytt.";
    }
}
