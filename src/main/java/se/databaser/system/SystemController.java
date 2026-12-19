package se.databaser.system;

import org.hibernate.Version;
import org.springframework.boot.SpringBootVersion;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vad som kör just nu, för uppstartsskärmen (static/splash.js) och splashvakten i CarAdvice.
 * Versionerna läses ur JVM:en, ramverken och databasen, så de kan inte bli gamla.
 */
@RestController
public class SystemController {

    private final SystemInfo systemInfo;

    public SystemController(SystemInfo systemInfo) {
        this.systemInfo = systemInfo;
    }

    @GetMapping("/api/system")
    public ResponseEntity<Map<String, Object>> system() {
        Map<String, Object> svar = new LinkedHashMap<>();
        svar.put("java", System.getProperty("java.version"));
        svar.put("springBoot", SpringBootVersion.getVersion());
        svar.put("hibernate", Version.getVersionString().replace(".Final", ""));
        try {
            SystemInfo.Info info = systemInfo.hamta();
            svar.put("db", "MySQL " + info.mysqlVersion());
            svar.put("image", info.image());
            svar.put("deployCommit", info.commit());
            svar.put("databaser", Map.of("bilverkstad", antal(info.tabellerI("bilverkstad")),
                    "vetclinic", antal(info.tabellerI("vetclinic"))));
        } catch (RuntimeException e) {
            svar.put("db", null);   // MySQL startar fortfarande
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(svar);
    }

    private static Map<String, Long> antal(List<SystemInfo.Tabell> tabeller) {
        return Map.of("tabeller", (long) tabeller.size(), "rader", tabeller.stream().mapToLong(SystemInfo.Tabell::rader).sum());
    }
}
