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
}
