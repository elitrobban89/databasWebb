package se.databaser.vetclinic;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** En rad i vetclinic.pet. Ägare och art är främmande nycklar. */
@Entity
@Table(name = "pet", catalog = "vetclinic")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pet_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @Column(nullable = false, length = 50)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "species_id")
    private Species species;

    @OneToMany(mappedBy = "pet")
    @OrderBy("visitDate")
    private List<Visit> visits = new ArrayList<>();

    protected Pet() {
    }

    public Pet(Owner owner, String name, Species species) {
        this.owner = owner;
        this.name = name;
        this.species = species;
    }

    public Integer getId() { return id; }
    public Owner getOwner() { return owner; }
    public void setOwner(Owner owner) { this.owner = owner; }
    public String getName() { return name; }
    public Species getSpecies() { return species; }
    public List<Visit> getVisits() { return visits; }

    public BigDecimal getTotalFee() {
        return visits.stream().map(Visit::getFee).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
