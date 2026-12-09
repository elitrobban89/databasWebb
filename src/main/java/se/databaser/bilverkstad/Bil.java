package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * En rad i bilverkstad.bil. Regnumret är primärnyckeln. I webbversionen är det bilen som bokas:
 * bilen äger kopplingen till verkstadstiderna (tabellen bokning).
 */
@Entity
@Table(name = "bil", catalog = "bilverkstad")
public class Bil {

    @Id
    @Column(length = 10)
    private String regnr;

    @ManyToOne(optional = false)
    @JoinColumn(name = "modell_id")
    private Bilmodell modell;

    @ManyToOne(optional = false)
    @JoinColumn(name = "agare_id")
    private Agare agare;

    private Integer arsmodell;

    @ManyToMany
    @JoinTable(name = "bokning", catalog = "bilverkstad",
            joinColumns = @JoinColumn(name = "regnr"),
            inverseJoinColumns = @JoinColumn(name = "tid_id"))
    private Set<Verkstadstid> tider = new HashSet<>();

    /** Servicehistoriken, senaste först. Ingen cascade: en bil med historik stoppas av FOREIGN KEY. */
    @OneToMany(mappedBy = "bil")
    @OrderBy("datum DESC")
    private List<Servicebesok> servicebesok = new ArrayList<>();

    protected Bil() {
    }

    public Bil(String regnr, Bilmodell modell, Agare agare, Integer arsmodell) {
        this.regnr = regnr;
        this.modell = modell;
        this.agare = agare;
        this.arsmodell = arsmodell;
    }

    public String getRegnr() { return regnr; }
    public Bilmodell getModell() { return modell; }
    public Agare getAgare() { return agare; }
    public Integer getArsmodell() { return arsmodell; }
    public Set<Verkstadstid> getTider() { return tider; }
    public List<Servicebesok> getServicebesok() { return servicebesok; }

    /** "KLR42V · Volvo V90 T4" */
    public String getBeskrivning() {
        return regnr + " · " + modell.getNamn();
    }
}
