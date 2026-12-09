package se.databaser.vetclinic;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** En rad i vetclinic.visit. Avgiften har CHECK (fee >= 0) i databasen. */
@Entity
@Table(name = "visit", catalog = "vetclinic")
public class Visit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "visit_id")
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pet_id")
    private Pet pet;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(nullable = false, length = 100)
    private String diagnosis;

    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal fee;

    protected Visit() {
    }

    public Visit(Pet pet, LocalDate visitDate, String diagnosis, BigDecimal fee) {
        this.pet = pet;
        this.visitDate = visitDate;
        this.diagnosis = diagnosis;
        this.fee = fee;
    }

    public Integer getId() { return id; }
    public Pet getPet() { return pet; }
    public LocalDate getVisitDate() { return visitDate; }
    public String getDiagnosis() { return diagnosis; }
    public BigDecimal getFee() { return fee; }
}
