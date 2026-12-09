package se.databaser.bilverkstad;

import jakarta.persistence.*;

/** En rad i bilverkstad.bilmodell, t.ex. Volvo V90 T4 (BENSIN). */
@Entity
@Table(name = "bilmodell", catalog = "bilverkstad")
public class Bilmodell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "modell_id")
    private Integer id;

    @Column(nullable = false, length = 50)
    private String marke;

    @Column(nullable = false, length = 50)
    private String modell;

    @Column(nullable = false, length = 30)
    private String motorbeteckning;

    /** BENSIN, DIESEL, HYBRID, LADDHYBRID eller EL (CHECK i tabellen). */
    @Column(nullable = false, length = 12)
    private String drivmedel;

    protected Bilmodell() {
    }

    public Integer getId() { return id; }
    public String getMarke() { return marke; }
    public String getModell() { return modell; }
    public String getMotorbeteckning() { return motorbeteckning; }
    public String getDrivmedel() { return drivmedel; }

    public boolean isEl() { return "EL".equals(drivmedel); }

    /** "Volvo V90 T4" */
    public String getNamn() {
        return marke + " " + modell + " " + motorbeteckning;
    }

    /** "Laddhybrid" */
    public String getDrivmedelText() {
        return drivmedel.charAt(0) + drivmedel.substring(1).toLowerCase();
    }
}
