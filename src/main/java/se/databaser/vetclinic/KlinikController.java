package se.databaser.vetclinic;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import se.databaser.system.SqlFraga;
import se.databaser.system.SqlKorning;
import se.databaser.system.Utfor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/klinik")
public class KlinikController {

    /** Uppgift 8: den säkra sökningen. Texten från besökaren blir en parameter, aldrig SQL-kod. */
    static final String SOK_SQL = """
            SELECT p.pet_id, p.name AS djur, s.name AS art, o.name AS agare, o.phone
            FROM pet p
            JOIN species s ON s.species_id = p.species_id
            JOIN owner o ON o.owner_id = p.owner_id
            WHERE p.name LIKE ?   -- sökordet skickas som parameter
            ORDER BY p.name;""";

    private final KlinikService klinik;
    private final SqlKorning sql;

    public KlinikController(KlinikService klinik, SqlKorning sql) {
        this.klinik = klinik;
        this.sql = sql;
    }

    @GetMapping
    public String oversikt(Model model) {
        model.addAttribute("aktiv", "klinik");
        model.addAttribute("agare", klinik.allaAgare());
        model.addAttribute("djur", klinik.allaDjur());
        model.addAttribute("arter", klinik.allaArter());
        model.addAttribute("idag", LocalDate.now());
        return "klinik";
    }

    @PostMapping("/besok")
    public String nyttBesok(@RequestParam int petId,
                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datum,
                            @RequestParam String diagnos, @RequestParam BigDecimal avgift, RedirectAttributes ra) {
        Utfor.andring(ra, () -> klinik.nyttBesok(petId, datum, diagnos, avgift));
        return "redirect:/klinik";
    }

    @PostMapping("/besok/ta-bort")
    public String taBortBesok(@RequestParam int visitId, RedirectAttributes ra) {
        Utfor.andring(ra, () -> klinik.taBortBesok(visitId));
        return "redirect:/klinik";
    }

    @PostMapping("/agare")
    public String nyAgare(@RequestParam String namn, @RequestParam String telefon, RedirectAttributes ra) {
        Utfor.andring(ra, () -> klinik.nyAgare(namn, telefon));
        return "redirect:/klinik";
    }

    @PostMapping("/djur")
    public String nyttDjur(@RequestParam int ownerId, @RequestParam String namn, @RequestParam int speciesId,
                           RedirectAttributes ra) {
        Utfor.andring(ra, () -> klinik.nyttDjur(ownerId, namn, speciesId));
        return "redirect:/klinik";
    }

    @PostMapping("/flytta")
    public String flytta(@RequestParam int petId, @RequestParam String namn, @RequestParam String telefon,
                         @RequestParam(defaultValue = "false") boolean avbryt, RedirectAttributes ra) {
        Utfor.andring(ra, () -> klinik.flyttaDjur(petId, namn, telefon, avbryt));
        return "redirect:/klinik";
    }

    @GetMapping("/sql")
    public String fragor(@RequestParam(required = false) String sok, Model model) {
        model.addAttribute("aktiv", "klinik");
        if (sok != null && !sok.isBlank()) {
            String sokord = sok.strip();
            model.addAttribute("sok", sokord);
            model.addAttribute("sokResultat", sql.kor("vetclinic", SOK_SQL, "%" + sokord + "%"));
            // Bara text att visa, körs aldrig: så blir SQL-koden om sökordet klistras in i strängen
            model.addAttribute("farligSql", "SELECT … WHERE p.name LIKE '%" + sokord + "%'");
        }
        model.addAttribute("sokSql", SOK_SQL);
        model.addAttribute("fragor", List.of(
                fraga("1", "Alla besök med djur och ägare (JOIN över tre tabeller)",
                        "Besöket pekar på djuret, djuret på ägaren och arten. Varje JOIN följer en främmande nyckel.",
                        """
                        SELECT v.visit_date, p.name AS djur, s.name AS art, o.name AS agare, v.diagnosis, v.fee
                        FROM visit v
                        JOIN pet p     ON p.pet_id = v.pet_id
                        JOIN species s ON s.species_id = p.species_id
                        JOIN owner o   ON o.owner_id = p.owner_id
                        ORDER BY v.visit_date;"""),
                fraga("2", "Antal besök och total avgift per ägare (LEFT JOIN + GROUP BY)",
                        "LEFT JOIN tar med ägare utan besök. COALESCE gör NULL till 0 för dem.",
                        """
                        SELECT o.name AS agare, COUNT(v.visit_id) AS antal_besok,
                               COALESCE(SUM(v.fee), 0) AS total_avgift
                        FROM owner o
                        LEFT JOIN pet p   ON p.owner_id = o.owner_id
                        LEFT JOIN visit v ON v.pet_id = p.pet_id
                        GROUP BY o.owner_id, o.name
                        ORDER BY total_avgift DESC;"""),
                fraga("3", "Antal djur per art (tabellen species från Del D)",
                        "Efter Del D ligger arten i en egen tabell, så varje art stavas på ett enda ställe.",
                        """
                        SELECT s.name AS art, COUNT(p.pet_id) AS antal_djur
                        FROM species s
                        LEFT JOIN pet p ON p.species_id = s.species_id
                        GROUP BY s.species_id, s.name
                        ORDER BY antal_djur DESC, s.name;"""),
                fraga("4", "Djur som aldrig har varit på besök",
                        "LEFT JOIN och IS NULL: djuren som saknar en matchande rad i visit.",
                        """
                        SELECT p.name AS djur, o.name AS agare
                        FROM pet p
                        JOIN owner o ON o.owner_id = p.owner_id
                        LEFT JOIN visit v ON v.pet_id = p.pet_id
                        WHERE v.visit_id IS NULL;""")));
        return "klinik-sql";
    }

    private SqlFraga fraga(String nr, String rubrik, String forklaring, String sqlText) {
        return new SqlFraga(nr, rubrik, forklaring, sqlText, sql.kor("vetclinic", sqlText));
    }
}
