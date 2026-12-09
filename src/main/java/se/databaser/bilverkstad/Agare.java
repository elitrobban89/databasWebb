package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

/**
 * En rad i bilverkstad.agare. I webbversionen bokas bilarna, inte ägaren: ägarens bokningar
 * nås via bilarna (bil.agare_id → bokning.regnr).
 */
@Entity
@Table(name = "agare", catalog = "bilverkstad")
public class Agare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agare_id")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String namn;

    @Column(length = 20)
    private String telefon;

    @Column(length = 100, unique = true)
    private String mejl;

    /** Bilarna som pekar på ägaren. Ingen cascade: en ägare med bilar stoppas av FOREIGN KEY. */
    @OneToMany(mappedBy = "agare")
    @OrderBy("regnr")
    private List<Bil> bilar = new ArrayList<>();

    protected Agare() {
    }

    public Agare(String namn, String telefon, String mejl) {
        this.namn = namn;
        this.telefon = telefon;
        this.mejl = mejl;
    }

    public Integer getId() { return id; }
    public String getNamn() { return namn; }
    public String getTelefon() { return telefon; }
    public String getMejl() { return mejl; }
    public List<Bil> getBilar() { return bilar; }

    /** "Sofia" */
    public String getFornamn() {
        int mellanslag = namn.indexOf(' ');
        return mellanslag > 0 ? namn.substring(0, mellanslag) : namn;
    }
}
