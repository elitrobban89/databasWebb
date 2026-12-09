package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** En rad i bilverkstad.verkstadstid, t.ex. "Däckbyte, måndag 13:00" med plats för max_bilar bilar. */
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

    @ManyToOne(optional = false)
    @JoinColumn(name = "mekaniker_id")
    private Mekaniker mekaniker;

    /** Ägarna som har bokat tiden. Ägaren äger kopplingen (tabellen bokning). */
    @ManyToMany(mappedBy = "tider")
    private Set<Agare> agare = new HashSet<>();

    protected Verkstadstid() {
    }

    public Verkstadstid(String namn, String veckodag, LocalTime starttid, int maxBilar, Mekaniker mekaniker) {
        this.namn = namn;
        this.veckodag = veckodag;
        this.starttid = starttid;
        this.maxBilar = maxBilar;
        this.mekaniker = mekaniker;
    }

    public Integer getId() { return id; }
    public String getNamn() { return namn; }
    public String getVeckodag() { return veckodag; }
    public LocalTime getStarttid() { return starttid; }
    public int getMaxBilar() { return maxBilar; }
    public Mekaniker getMekaniker() { return mekaniker; }
    public Set<Agare> getAgare() { return agare; }

    public int getAntalBokade() { return agare.size(); }
    public int getLediga() { return Math.max(0, maxBilar - agare.size()); }
    public boolean isFullbokad() { return agare.size() >= maxBilar; }

    /** Hur full tiden är, 0–100, för beläggningsmätaren. */
    public int getProcent() {
        return Math.min(100, Math.round(100f * agare.size() / maxBilar));
    }

    public List<Agare> getAgareSorterade() {
        return agare.stream().sorted(Comparator.comparing(Agare::getNamn)).toList();
    }

    public String getRubrik() {
        return namn + ", " + Veckodagar.visning(veckodag) + " " + starttid;
    }
}
