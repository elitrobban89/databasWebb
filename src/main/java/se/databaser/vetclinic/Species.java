package se.databaser.vetclinic;

import jakarta.persistence.*;

/** En rad i vetclinic.species (Del D: arten i en egen tabell). */
@Entity
@Table(name = "species", catalog = "vetclinic")
public class Species {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "species_id")
    private Integer id;

    @Column(nullable = false, length = 30, unique = true)
    private String name;

    protected Species() {
    }

    public Integer getId() { return id; }
    public String getName() { return name; }

    /** En ikon efter artens namn, för sidan. Okända arter får en tass. */
    public String getIkon() {
        String n = name.toLowerCase();
        if (n.contains("hund")) return "🐕";
        if (n.contains("katt")) return "🐈";
        if (n.contains("kanin")) return "🐇";
        if (n.contains("hamster") || n.contains("marsvin")) return "🐹";
        if (n.contains("gecko") || n.contains("ödla") || n.contains("leguan")) return "🦎";
        if (n.contains("orm")) return "🐍";
        if (n.contains("fågel") || n.contains("papegoja") || n.contains("undulat")) return "🦜";
        if (n.contains("fisk")) return "🐠";
        if (n.contains("häst")) return "🐴";
        if (n.contains("sköldpadda")) return "🐢";
        return "🐾";
    }
}
