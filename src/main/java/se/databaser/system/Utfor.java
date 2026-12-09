package se.databaser.system;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.function.Supplier;

/**
 * Kör en ändring och lägger svaret i adressen (?ok=… eller ?fel=…&mysql=…) inför omdirigeringen.
 * Ingen session behövs, vilket är viktigt i en iframe på en annan sajt.
 */
public final class Utfor {

    private Utfor() {
    }

    public static void andring(RedirectAttributes ra, Supplier<String> andring) {
        try {
            ra.addAttribute("ok", andring.get());
        } catch (RuntimeException e) {
            if (DatabasFel.arAnslutningsfel(e)) {
                throw e;
            }
            DatabasFel.Meddelande m = DatabasFel.tolka(e);
            ra.addAttribute("fel", m.text());
            if (m.mysql() != null) {
                ra.addAttribute("mysql", m.mysql());
            }
        }
    }
}
