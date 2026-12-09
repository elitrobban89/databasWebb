package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * En rad i bilverkstad.servicebesok: en bil som har varit inne på service. Priset sparas på
 * besöket, så att historiken visar vad det kostade då, även om servicetypens pris har ändrats.
 */
@Entity
@Table(name = "servicebesok", catalog = "bilverkstad")
public class Servicebesok {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "besok_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "regnr")
    private Bil bil;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servicetyp_id")
    private Servicetyp servicetyp;

    @Column(nullable = false)
    private LocalDate datum;

    /** Mätarställning i mil. */
    private Integer matarstallning;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pris;

    protected Servicebesok() {
    }

    public Integer getId() { return id; }
    public Bil getBil() { return bil; }
    public Servicetyp getServicetyp() { return servicetyp; }
    public LocalDate getDatum() { return datum; }
    public Integer getMatarstallning() { return matarstallning; }
    public BigDecimal getPris() { return pris; }
}
