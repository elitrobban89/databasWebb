package se.databaser.bilverkstad;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import se.databaser.system.SqlFraga;
import se.databaser.system.SqlKorning;
import se.databaser.system.Utfor;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequestMapping("/bilverkstad")
public class BilverkstadController {

    private final VerkstadService verkstad;
    private final SqlKorning sql;

    public BilverkstadController(VerkstadService verkstad, SqlKorning sql) {
        this.verkstad = verkstad;
        this.sql = sql;
    }

    @GetMapping
    public String schema(@RequestParam(defaultValue = "MANDAG") String dag, Model model) {
        if (!Veckodagar.finns(dag)) {
            dag = "MANDAG";
        }
        model.addAttribute("aktiv", "bilverkstad");
        model.addAttribute("dag", dag);
        model.addAttribute("dagar", Veckodagar.ALLA);
        model.addAttribute("antalPerDag", verkstad.antalTiderPerDag());
        model.addAttribute("tider", verkstad.findByVeckodag(dag));
        model.addAttribute("agare", verkstad.allaAgare());
        model.addAttribute("bilar", verkstad.allaBilar());
        model.addAttribute("modeller", verkstad.allaModeller());
        model.addAttribute("mekaniker", verkstad.allaMekaniker());
        return "bilverkstad";
    }

    @PostMapping("/boka")
    public String boka(@RequestParam String regnr, @RequestParam int tidId, @RequestParam String dag,
                       RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.boka(regnr, tidId));
        return tillbaka(ra, dag);
    }

    @PostMapping("/avboka")
    public String avboka(@RequestParam String regnr, @RequestParam int tidId, @RequestParam String dag,
                         RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.avboka(regnr, tidId));
        return tillbaka(ra, dag);
    }

    @PostMapping("/bil")
    public String nyBil(@RequestParam String regnr, @RequestParam int modellId, @RequestParam int agareId,
                        @RequestParam(required = false) Integer arsmodell, @RequestParam String dag,
                        RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.nyBil(regnr, modellId, agareId, arsmodell));
        return tillbaka(ra, dag);
    }

    @PostMapping("/bil/ta-bort")
    public String taBortBil(@RequestParam String regnr, @RequestParam String dag, RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.taBortBil(regnr));
        return tillbaka(ra, dag);
    }

    @PostMapping("/agare")
    public String nyAgare(@RequestParam String namn, @RequestParam(required = false) String telefon,
                          @RequestParam(required = false) String mejl, @RequestParam String dag,
                          RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.nyAgare(namn, telefon, mejl));
        return tillbaka(ra, dag);
    }

    @PostMapping("/agare/ta-bort")
    public String taBortAgare(@RequestParam int agareId, @RequestParam String dag, RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.taBortAgare(agareId));
        return tillbaka(ra, dag);
    }

    @PostMapping("/tid")
    public String nyTid(@RequestParam String namn, @RequestParam String veckodag,
                        @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime starttid,
                        @RequestParam int maxBilar, @RequestParam BigDecimal pris, @RequestParam int mekanikerId,
                        RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.nyTid(namn, veckodag, starttid, maxBilar, pris, mekanikerId));
        return tillbaka(ra, veckodag);
    }

    @PostMapping("/tid/ta-bort")
    public String taBortTid(@RequestParam int tidId, @RequestParam String dag, RedirectAttributes ra) {
        Utfor.andring(ra, () -> verkstad.taBortTid(tidId));
        return tillbaka(ra, dag);
    }

    private static String tillbaka(RedirectAttributes ra, String dag) {
        ra.addAttribute("dag", Veckodagar.finns(dag) ? dag : "MANDAG");
        return "redirect:/bilverkstad";
    }

    /** De fem SQL-frågorna ur README:n i Inl 3, körda live. Fråga 1 tar veckodagen som parameter. */
    @GetMapping("/sql")
    public String fragor(@RequestParam(defaultValue = "MANDAG") String dag, Model model) {
        if (!Veckodagar.finns(dag)) {
            dag = "MANDAG";
        }
        model.addAttribute("aktiv", "bilverkstad");
        model.addAttribute("dag", dag);
        model.addAttribute("dagar", Veckodagar.ALLA);
        model.addAttribute("fragor", List.of(
                fraga("1", "Verkstadstider en viss veckodag, sorterade på starttid",
                        "WHERE filtrerar fram dagen, ORDER BY sorterar på starttid. Veckodagen skickas som parameter (?), aldrig som text i SQL-koden.",
                        """
                        SELECT tid_id, namn, veckodag, starttid, max_bilar
                        FROM verkstadstid
                        WHERE veckodag = ?   -- veckodagen du valt
                        ORDER BY starttid;   -- tidigast först""", dag),
                fraga("2", "Verkstadstider med mekanikerns namn (JOIN)",
                        "En verkstadstid sparar bara mekanikerns id. JOIN kopplar ihop raden med mekanikern som har samma id.",
                        """
                        SELECT v.namn AS tid, v.veckodag, v.starttid, m.namn AS mekaniker
                        FROM verkstadstid v
                        JOIN mekaniker m ON v.mekaniker_id = m.mekaniker_id
                        ORDER BY v.tid_id;"""),
                fraga("3", "Antal verkstadstider per mekaniker (GROUP BY)",
                        "GROUP BY lägger tiderna för samma mekaniker i en grupp, COUNT(*) räknar raderna i varje grupp.",
                        """
                        SELECT m.namn AS mekaniker, COUNT(*) AS antal_tider
                        FROM mekaniker m
                        JOIN verkstadstid v ON v.mekaniker_id = m.mekaniker_id
                        GROUP BY m.mekaniker_id, m.namn
                        ORDER BY m.namn;"""),
                fraga("4", "Mekaniker utan verkstadstider (LEFT JOIN)",
                        "LEFT JOIN tar med alla mekaniker. Saknas en matchande tid blir tidens kolumner NULL, och WHERE behåller just dem.",
                        """
                        SELECT m.mekaniker_id, m.namn, m.telefon
                        FROM mekaniker m
                        LEFT JOIN verkstadstid v ON v.mekaniker_id = m.mekaniker_id
                        WHERE v.tid_id IS NULL;"""),
                fraga("5", "Antal bokningar per verkstadstid (VG)",
                        "Varje bokning är en rad i kopplingstabellen bokning. Boka en tid i schemat och kör sidan igen: siffran ändras.",
                        """
                        SELECT v.tid_id, v.namn, v.veckodag, v.starttid, COUNT(*) AS antal_bokningar
                        FROM verkstadstid v
                        JOIN bokning b ON b.tid_id = v.tid_id
                        GROUP BY v.tid_id, v.namn, v.veckodag, v.starttid
                        ORDER BY antal_bokningar DESC, v.tid_id;"""),
                fraga("6", "Vem har bokat vad? Bil, modell och ägare (JOIN över fem tabeller)",
                        "Extra i webbversionen, där bokningen gäller en bil. Kopplingstabellen bokning leder via bil till bilmodell och ägare.",
                        """
                        SELECT v.namn AS tjanst, v.veckodag, v.starttid, bk.regnr,
                               CONCAT(m.marke, ' ', m.modell, ' ', m.motorbeteckning) AS bilmodell,
                               m.drivmedel, a.namn AS agare, v.pris AS grundpris
                        FROM bokning bk
                        JOIN verkstadstid v ON v.tid_id = bk.tid_id
                        JOIN bil b ON b.regnr = bk.regnr
                        JOIN bilmodell m ON m.modell_id = b.modell_id
                        JOIN agare a ON a.agare_id = b.agare_id
                        ORDER BY v.tid_id, a.namn;""")));
        return "bilverkstad-sql";
    }

    private SqlFraga fraga(String nr, String rubrik, String forklaring, String sqlText, Object... parametrar) {
        return new SqlFraga(nr, rubrik, forklaring, sqlText, sql.kor("bilverkstad", sqlText, parametrar));
    }
}
