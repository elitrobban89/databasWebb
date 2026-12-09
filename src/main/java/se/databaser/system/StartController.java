package se.databaser.system;

import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StartController {

    private final SystemInfo systemInfo;
    private final AterstallService aterstall;
    private final JdbcTemplate jdbc;

    public StartController(SystemInfo systemInfo, AterstallService aterstall, JdbcTemplate jdbc) {
        this.systemInfo = systemInfo;
        this.aterstall = aterstall;
        this.jdbc = jdbc;
    }

    @GetMapping("/")
    public String start(Model model) {
        model.addAttribute("info", systemInfo.hamta());
        model.addAttribute("aktiv", "start");
        return "start";
    }

    @PostMapping("/aterstall")
    public String aterstall(RedirectAttributes ra) {
        Utfor.andring(ra, aterstall::aterstall);
        return "redirect:/";
    }

    /** Renders hälsokontroll: 200 först när MySQL svarar, så att en ny deploy inte tar över för tidigt. */
    @GetMapping("/halsa")
    @ResponseBody
    public ResponseEntity<String> halsa() {
        try {
            jdbc.queryForObject("SELECT 1", Integer.class);
            return ResponseEntity.ok("ok");
        } catch (RuntimeException e) {
            return ResponseEntity.status(503).body("databasen startar");
        }
    }
}
