package se.databaser.bilverkstad;

import jakarta.persistence.*;

/** En rad i bilverkstad.mekaniker. */
@Entity
@Table(name = "mekaniker", catalog = "bilverkstad")
public class Mekaniker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mekaniker_id")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String namn;

    @Column(length = 20)
    private String telefon;

    protected Mekaniker() {
    }

    public Integer getId() { return id; }
    public String getNamn() { return namn; }
    public String getTelefon() { return telefon; }
}
