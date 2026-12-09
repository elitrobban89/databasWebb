package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

/** En rad i bilverkstad.agare. Bokningarna ligger i kopplingstabellen bokning (VG-delen i Inl 3). */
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

    @ManyToMany
    @JoinTable(name = "bokning", catalog = "bilverkstad",
            joinColumns = @JoinColumn(name = "agare_id"),
            inverseJoinColumns = @JoinColumn(name = "tid_id"))
    private Set<Verkstadstid> tider = new HashSet<>();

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
    public Set<Verkstadstid> getTider() { return tider; }
}
