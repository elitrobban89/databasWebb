package se.databaser.bilverkstad;

import jakarta.persistence.*;

import java.math.BigDecimal;

/** En rad i bilverkstad.servicetyp, t.ex. Basservice för 5 000 kr. */
@Entity
@Table(name = "servicetyp", catalog = "bilverkstad")
public class Servicetyp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "servicetyp_id")
    private Integer id;

    @Column(nullable = false, length = 50, unique = true)
    private String namn;

    @Column(length = 500)
    private String innehall;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pris;

    protected Servicetyp() {
    }

    public Integer getId() { return id; }
    public String getNamn() { return namn; }
    public String getInnehall() { return innehall; }
    public BigDecimal getPris() { return pris; }
}
