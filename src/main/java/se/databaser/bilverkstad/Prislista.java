package se.databaser.bilverkstad;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Påhittade priser: tidens grundpris gånger ett påslag för bilens storlek och drivmedel,
 * avrundat till närmaste tiotal kronor. Sidan når den som ${@prislista}.
 */
@Component("prislista")
public class Prislista {

    private static final Set<String> STORA = Set.of("V90", "S90", "XC90", "EX90");
    private static final Set<String> MELLAN = Set.of("V60", "S60", "XC60", "EX60", "V70");

    private static final Map<String, BigDecimal> DRIVMEDEL = Map.of(
            "BENSIN", new BigDecimal("1.00"),
            "DIESEL", new BigDecimal("1.05"),
            "HYBRID", new BigDecimal("1.10"),
            "LADDHYBRID", new BigDecimal("1.20"),
            "EL", new BigDecimal("0.90"));

    /** Vad tiden kostar för bilen, i hela kronor. */
    public int pris(Verkstadstid tid, Bil bil) {
        BigDecimal kr = tid.getPris()
                .multiply(storlek(bil.getModell()))
                .multiply(DRIVMEDEL.getOrDefault(bil.getModell().getDrivmedel(), BigDecimal.ONE));
        return kr.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).intValue() * 10;
    }

    /** Summan för alla bokade bilar på tiden. */
    public int summa(Verkstadstid tid) {
        return tid.getBilar().stream().mapToInt(b -> pris(tid, b)).sum();
    }

    /** Hur priset räknades fram, för en tooltip: "1 500 kr × 1,20 stor bil × 1,20 laddhybrid". */
    public String forklaring(Verkstadstid tid, Bil bil) {
        StringBuilder text = new StringBuilder(kronor(tid.getPris().intValue()) + " grundpris");
        BigDecimal s = storlek(bil.getModell());
        if (s.compareTo(BigDecimal.ONE) != 0) {
            text.append(" × ").append(faktor(s)).append(STORA.contains(bil.getModell().getModell()) ? " stor bil" : " mellanstor bil");
        }
        BigDecimal d = DRIVMEDEL.getOrDefault(bil.getModell().getDrivmedel(), BigDecimal.ONE);
        if (d.compareTo(BigDecimal.ONE) != 0) {
            text.append(" × ").append(faktor(d)).append(' ').append(bil.getModell().getDrivmedelText().toLowerCase());
        }
        return text.toString();
    }

    private static BigDecimal storlek(Bilmodell modell) {
        if (STORA.contains(modell.getModell())) {
            return new BigDecimal("1.20");
        }
        if (MELLAN.contains(modell.getModell())) {
            return new BigDecimal("1.10");
        }
        return BigDecimal.ONE;
    }

    private static String faktor(BigDecimal f) {
        return f.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    /** Samma som kronor(), för sidan: ${@prislista.kr(1500)} */
    public String kr(int kr) {
        return kronor(kr);
    }

    /** 1500 → "1 500 kr" */
    public static String kronor(int kr) {
        return String.format(Locale.ROOT, "%,d kr", kr).replace(',', ' ');
    }
}
