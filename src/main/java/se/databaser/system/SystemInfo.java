package se.databaser.system;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Det som visas i Docker-panelen: MySQL-servern, containern och antal rader per tabell. */
@Component
public class SystemInfo {

    public record Tabell(String databas, String namn, long rader) {
    }

    public record Info(String mysqlVersion, String mysqlUtgava, String containerId, String image,
                       boolean iDocker, String containerUppe, LocalDateTime databasenByggd,
                       List<Tabell> tabeller, String commit) {

        /** Tabellerna i en databas, för panelens två grupper. */
        public List<Tabell> tabellerI(String databas) {
            return tabeller.stream().filter(t -> t.databas().equals(databas)).toList();
        }
    }

    /** Tabellerna i panelen, i den ordning de visas. */
    private static final List<Tabell> TABELLER = List.of(
            new Tabell("bilverkstad", "mekaniker", 0), new Tabell("bilverkstad", "verkstadstid", 0),
            new Tabell("bilverkstad", "agare", 0), new Tabell("bilverkstad", "bokning", 0),
            new Tabell("bilverkstad", "bil", 0), new Tabell("bilverkstad", "bilmodell", 0),
            new Tabell("bilverkstad", "servicetyp", 0), new Tabell("bilverkstad", "servicebesok", 0),
            new Tabell("vetclinic", "owner", 0), new Tabell("vetclinic", "pet", 0),
            new Tabell("vetclinic", "species", 0), new Tabell("vetclinic", "visit", 0));

    private final JdbcTemplate jdbc;

    public SystemInfo(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Info hamta() {
        Map<String, Object> server = jdbc.queryForMap(
                "SELECT VERSION() AS version, @@version_comment AS utgava, @@hostname AS host");

        // Ett enda anrop: SELECT 'bilverkstad', 'mekaniker', COUNT(*) FROM bilverkstad.mekaniker UNION ALL ...
        String sql = String.join(" UNION ALL ", TABELLER.stream()
                .map(t -> "SELECT '%s', '%s', COUNT(*) FROM %s.%s".formatted(t.databas(), t.namn(), t.databas(), t.namn()))
                .toList());
        List<Tabell> tabeller = new ArrayList<>(jdbc.query(sql,
                (rs, i) -> new Tabell(rs.getString(1), rs.getString(2), rs.getLong(3))));

        LocalDateTime byggd = jdbc.queryForObject(
                "SELECT MIN(CREATE_TIME) FROM information_schema.TABLES WHERE TABLE_SCHEMA IN ('bilverkstad', 'vetclinic')",
                LocalDateTime.class);

        String image = Optional.ofNullable(System.getenv("MYSQL_IMAGE")).orElse("mysql");
        String commit = Optional.ofNullable(System.getenv("RENDER_GIT_COMMIT"))
                .map(c -> c.length() > 7 ? c.substring(0, 7) : c).orElse(null);

        return new Info(
                String.valueOf(server.get("version")),
                String.valueOf(server.get("utgava")),
                String.valueOf(server.get("host")),
                image,
                Files.exists(Path.of("/.dockerenv")) || System.getenv("MYSQL_MAJOR") != null,
                containerUppe(),
                byggd,
                tabeller,
                commit);
    }

    /** Hur länge containern har varit igång: process 1 är docker/start.sh. */
    private static String containerUppe() {
        return ProcessHandle.of(1)
                .flatMap(p -> p.info().startInstant())
                .map(start -> formatera(Duration.between(start, Instant.now())))
                .orElse("okänt");
    }

    private static String formatera(Duration d) {
        long min = d.toMinutes();
        if (min < 1) {
            return "under en minut";
        }
        if (min < 60) {
            return min + " min";
        }
        return d.toHours() + " h " + (min % 60) + " min";
    }

    public static ZoneId zon() {
        return ZoneId.of("Europe/Stockholm");
    }
}
