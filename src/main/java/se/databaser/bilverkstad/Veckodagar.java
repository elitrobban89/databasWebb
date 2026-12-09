package se.databaser.bilverkstad;

import java.util.LinkedHashMap;
import java.util.Map;

/** Värdena i verkstadstid.veckodag (CHECK i create.sql) och hur de visas. */
public final class Veckodagar {

    public static final Map<String, String> ALLA = new LinkedHashMap<>();

    static {
        ALLA.put("MANDAG", "Måndag");
        ALLA.put("TISDAG", "Tisdag");
        ALLA.put("ONSDAG", "Onsdag");
        ALLA.put("TORSDAG", "Torsdag");
        ALLA.put("FREDAG", "Fredag");
        ALLA.put("LORDAG", "Lördag");
        ALLA.put("SONDAG", "Söndag");
    }

    private Veckodagar() {
    }

    public static String visning(String veckodag) {
        return ALLA.getOrDefault(veckodag, veckodag);
    }

    public static boolean finns(String veckodag) {
        return veckodag != null && ALLA.containsKey(veckodag);
    }
}
