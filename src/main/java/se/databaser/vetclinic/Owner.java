package se.databaser.vetclinic;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** En rad i vetclinic.owner. */
@Entity
@Table(name = "owner", catalog = "vetclinic")
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "owner_id")
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 20, unique = true)
    private String phone;

    @OneToMany(mappedBy = "owner")
    @OrderBy("name")
    private List<Pet> pets = new ArrayList<>();

    protected Owner() {
    }

    public Owner(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public List<Pet> getPets() { return pets; }

    /** Summan av alla besök för ägarens djur. */
    public BigDecimal getTotalFee() {
        return pets.stream().map(Pet::getTotalFee).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getAntalBesok() {
        return pets.stream().mapToInt(p -> p.getVisits().size()).sum();
    }
}
