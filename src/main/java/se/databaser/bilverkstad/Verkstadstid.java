package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * En rad i bilverkstad.verkstadstid, t.ex. "Däckbyte, måndag 13:00" med plats för max_bilar bilar.
 * pris är grundpriset. Vad det kostar för en viss bil räknar Prislista ut.
 */
@Entity
@Table(name = "verkstadstid", catalog = "bilverkstad")
public class Verkstadstid {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tid_id")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String namn;

    @Column(nullable = false, length = 10)
    private String veckodag;

    @Column(nullable = false)
    private LocalTime starttid;

    @Column(name = "max_bilar", nullable = false)
    private int maxBilar;

    /** Grundpris i kr, CHECK (pris >= 0). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pris;

    @ManyToOne(optional = false)
    @JoinColumn(name = "mekaniker_id")
    private Mekaniker mekaniker;

    /** Bilarna som är bokade på tiden. Bilen äger kopplingen (tabellen bokning). */
    @ManyToMany(mappedBy = "tider")
    private Set<Bil> bilar = new HashSet<>();

    protected Verkstadstid() {
    }

    public Verkstadstid(String namn, String veckodag, LocalTime starttid, int maxBilar, BigDecimal pris,
                        Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.pris = pris;
        this.mekaniker = mekaniker;
    }

    public Integer getId() { return id; }
    public String getNamn() { return namn; }
    public String getVeckodag() { return veckodag; }
    public LocalTime getStarttid() { return starttid; }
    public int getMaxBilar() { return maxBilar; }
    public BigDecimal getPris() { return pris; }
    public Mekaniker getMekaniker() { return mekaniker; }
    public Set<Bil> getBilar() { return bilar; }

    public int getAntalBokade() { return bilar.size(); }
    public boolean isFullbokad() { return bilar.size() >= maxBilar; }

    /** Bokade bilar sorterade på ägarens namn och sedan regnummer. */
    public List<Bil> getBilarSorterade() {
        return bilar.stream()
                .sorted(Comparator.comparing((Bil b) -> b.getAgare().getNamn()).thenComparing(Bil::getRegnr))
                .toList();
    }

    /** Elbilsservice är bara för elbilar. */
    public boolean isBaraElbilar() { return namn.toLowerCase().contains("elbil"); }

    /** Oljebyte, och de två servicetyperna där oljebyte ingår, kräver en förbränningsmotor. */
    public boolean isBaraMotorolja() {
        String tjanst = namn.toLowerCase();
        return !isBaraElbilar() && (tjanst.contains("olj") || tjanst.contains("basservice")
                || tjanst.contains("underhållsservice"));
    }

    /** Passar tjänsten bilen? Hybrider och laddhybrider har motorolja och räknas inte som elbilar. */
    public boolean passar(Bil bil) {
        return bil.getModell().isEl() ? !isBaraMotorolja() : !isBaraElbilar();
    }

    /** Bilarna som kan väljas i bokningslistan. */
    public List<Bil> passande(List<Bil> alla) {
        return alla.stream().filter(this::passar).toList();
    }

    public String getRubrik() {
        return namn + ", " + Veckodagar.visning(veckodag) + " " + starttid;
    }
}
