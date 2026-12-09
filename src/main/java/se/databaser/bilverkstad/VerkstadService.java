package se.databaser.bilverkstad;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.databaser.system.Regelbrott;

import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bilverkstadens databasanrop med JPA, i samma stil som VerkstadstidRepository och
 * AgareRepository i Inl 3. Spring öppnar och stänger transaktionen (@Transactional) i stället
 * för begin/commit/rollback för hand.
 */
@Service
public class VerkstadService {

    @PersistenceContext
    private EntityManager em;

    /** findByVeckodag: JPQL med namngiven parameter, sorterad på starttid. */
    @Transactional(readOnly = true)
    public List<Verkstadstid> findByVeckodag(String veckodag) {
        return em.createQuery(
                        "SELECT t FROM Verkstadstid t WHERE t.veckodag = :veckodag ORDER BY t.starttid",
                        Verkstadstid.class)
                .setParameter("veckodag", veckodag)
                .getResultList();
    }

    /** Antal tider per veckodag, för flikarna. Dagar utan tider får 0. */
    @Transactional(readOnly = true)
    public Map<String, Long> antalTiderPerDag() {
        Map<String, Long> antal = new LinkedHashMap<>();
        Veckodagar.ALLA.keySet().forEach(dag -> antal.put(dag, 0L));
        em.createQuery("SELECT t.veckodag, COUNT(t) FROM Verkstadstid t GROUP BY t.veckodag", Object[].class)
                .getResultList()
                .forEach(rad -> antal.put((String) rad[0], (Long) rad[1]));
        return antal;
    }

    @Transactional(readOnly = true)
    public List<Agare> allaAgare() {
        return em.createQuery("SELECT a FROM Agare a ORDER BY a.namn", Agare.class).getResultList();
    }

    @Transactional(readOnly = true)
    public List<Mekaniker> allaMekaniker() {
        return em.createQuery("SELECT m FROM Mekaniker m ORDER BY m.namn", Mekaniker.class).getResultList();
    }

    /** Bokar en ägare på en tid: en ny rad i kopplingstabellen bokning. */
    @Transactional
    public String boka(int agareId, int tidId) {
        Agare agare = hittaAgare(agareId);
        Verkstadstid tid = hittaTid(tidId);
        if (agare.getTider().contains(tid)) {
            throw new Regelbrott(agare.getNamn() + " har redan bokat " + tid.getRubrik() + ".");
        }
        long bokade = em.createQuery(
                        "SELECT COUNT(a) FROM Agare a JOIN a.tider t WHERE t.id = :tidId", Long.class)
                .setParameter("tidId", tidId)
                .getSingleResult();
        if (bokade >= tid.getMaxBilar()) {
            throw new Regelbrott(tid.getRubrik() + " är fullbokad (" + bokade + " av "
                    + tid.getMaxBilar() + " platser).");
        }
        agare.getTider().add(tid);
        em.flush();
        return agare.getNamn() + " är bokad på " + tid.getRubrik() + ".";
    }

    @Transactional
    public String avboka(int agareId, int tidId) {
        Agare agare = hittaAgare(agareId);
        Verkstadstid tid = hittaTid(tidId);
        if (!agare.getTider().remove(tid)) {
            throw new Regelbrott(agare.getNamn() + " har ingen bokning på " + tid.getRubrik() + ".");
        }
        em.flush();
        return agare.getNamn() + " är avbokad från " + tid.getRubrik() + ".";
    }

    @Transactional
    public String nyAgare(String namn, String telefon, String mejl) {
        Agare agare = new Agare(tomTillNull(namn), tomTillNull(telefon), tomTillNull(mejl));
        em.persist(agare);
        em.flush();
        return agare.getNamn() + " är tillagd som ägare (agare_id " + agare.getId() + ").";
    }

    @Transactional
    public String taBortAgare(int agareId) {
        Agare agare = hittaAgare(agareId);
        em.remove(agare);
        em.flush();
        return agare.getNamn() + " är borttagen.";
    }

    @Transactional
    public String nyTid(String namn, String veckodag, LocalTime starttid, int maxBilar, int mekanikerId) {
        Mekaniker mekaniker = em.find(Mekaniker.class, mekanikerId);
        if (mekaniker == null) {
            throw new Regelbrott("Mekanikern finns inte.");
        }
        Verkstadstid tid = new Verkstadstid(tomTillNull(namn), veckodag, starttid, maxBilar, mekaniker);
        em.persist(tid);
        em.flush();
        return tid.getRubrik() + " är tillagd (tid_id " + tid.getId() + ").";
    }

    @Transactional
    public String taBortTid(int tidId) {
        Verkstadstid tid = hittaTid(tidId);
        em.remove(tid);
        em.flush();
        return tid.getRubrik() + " är borttagen.";
    }

    private Agare hittaAgare(int id) {
        Agare agare = em.find(Agare.class, id);
        if (agare == null) {
            throw new Regelbrott("Ägaren finns inte (agare_id " + id + ").");
        }
        return agare;
    }

    private Verkstadstid hittaTid(int id) {
        Verkstadstid tid = em.find(Verkstadstid.class, id);
        if (tid == null) {
            throw new Regelbrott("Verkstadstiden finns inte (tid_id " + id + ").");
        }
        return tid;
    }

    static String tomTillNull(String text) {
        return text == null || text.isBlank() ? null : text.strip();
    }
}
