package se.databaser.vetclinic;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.databaser.system.Regelbrott;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Veterinärklinikens databasanrop med JPA (Inl 2, Del C–D). */
@Service
public class KlinikService {

    @PersistenceContext
    private EntityManager em;

    @Transactional(readOnly = true)
    public List<Owner> allaAgare() {
        return em.createQuery("SELECT o FROM Owner o ORDER BY o.name", Owner.class).getResultList();
    }

    @Transactional(readOnly = true)
    public List<Pet> allaDjur() {
        return em.createQuery(
                "SELECT p FROM Pet p JOIN FETCH p.owner JOIN FETCH p.species ORDER BY p.name", Pet.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Species> allaArter() {
        return em.createQuery("SELECT s FROM Species s ORDER BY s.name", Species.class).getResultList();
    }

    @Transactional
    public String nyttBesok(int petId, LocalDate datum, String diagnos, BigDecimal avgift) {
        Pet pet = hittaDjur(petId);
        Visit besok = new Visit(pet, datum, tomTillNull(diagnos), avgift);
        em.persist(besok);
        em.flush();
        return "Besöket för " + pet.getName() + " är sparat (visit_id " + besok.getId() + ").";
    }

    @Transactional
    public String taBortBesok(int visitId) {
        Visit besok = em.find(Visit.class, visitId);
        if (besok == null) {
            throw new Regelbrott("Besöket finns inte (visit_id " + visitId + ").");
        }
        em.remove(besok);
        em.flush();
        return "Besöket \"" + besok.getDiagnosis() + "\" för " + besok.getPet().getName() + " är borttaget.";
    }

    @Transactional
    public String nyAgare(String namn, String telefon) {
        Owner owner = new Owner(tomTillNull(namn), tomTillNull(telefon));
        em.persist(owner);
        em.flush();
        return owner.getName() + " är tillagd som ägare (owner_id " + owner.getId() + ").";
    }

    @Transactional
    public String nyttDjur(int ownerId, String namn, int speciesId) {
        Owner owner = em.find(Owner.class, ownerId);
        Species art = em.find(Species.class, speciesId);
        if (owner == null || art == null) {
            throw new Regelbrott("Ägaren eller arten finns inte.");
        }
        Pet pet = new Pet(owner, tomTillNull(namn), art);
        em.persist(pet);
        em.flush();
        return pet.getName() + " (" + art.getName() + ") är registrerad hos " + owner.getName() + ".";
    }

    /**
     * Uppgift 6: en ny ägare och flytten av djuret i SAMMA transaktion. Antingen sparas båda
     * ändringarna eller ingen. Med avbrytEfterInsert kastas ett fel mellan stegen, så att
     * ROLLBACK syns: ägaren som redan lagts in försvinner igen.
     */
    @Transactional
    public String flyttaDjur(int petId, String namn, String telefon, boolean avbrytEfterInsert) {
        Pet pet = hittaDjur(petId);
        String tidigareAgare = pet.getOwner().getName();

        // Steg 1: INSERT INTO owner ...
        Owner ny = new Owner(tomTillNull(namn), tomTillNull(telefon));
        em.persist(ny);
        em.flush();

        if (avbrytEfterInsert) {
            throw new Regelbrott("Transaktionen avbröts efter INSERT och rullades tillbaka (ROLLBACK): "
                    + ny.getName() + " (owner_id " + ny.getId() + ") sparades aldrig och "
                    + pet.getName() + " ligger kvar hos " + tidigareAgare + ".");
        }

        // Steg 2: UPDATE pet SET owner_id = ... WHERE pet_id = ...
        pet.setOwner(ny);
        em.flush();
        return "COMMIT: " + ny.getName() + " är ny ägare (owner_id " + ny.getId() + ") och "
                + pet.getName() + " har flyttat dit från " + tidigareAgare + ".";
    }

    private Pet hittaDjur(int id) {
        Pet pet = em.find(Pet.class, id);
        if (pet == null) {
            throw new Regelbrott("Djuret finns inte (pet_id " + id + ").");
        }
        return pet;
    }

    private static String tomTillNull(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
