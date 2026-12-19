package se.databaser.bilverkstad;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.databaser.system.Regelbrott;

import java.math.BigDecimal;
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

    private final Prislista prislista;

    public VerkstadService(Prislista prislista) {
        this.prislista = prislista;
    }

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

    /** Alla bilar med modell och ägare, sorterade på ägarens namn och regnummer. */
    @Transactional(readOnly = true)
    public List<Bil> allaBilar() {
        return em.createQuery("""
                        SELECT b FROM Bil b JOIN FETCH b.modell JOIN FETCH b.agare a
                        ORDER BY a.namn, b.regnr""", Bil.class)
                .getResultList();
    }

    @Transactional(readOnly = true)
    public List<Bilmodell> allaModeller() {
        return em.createQuery("SELECT m FROM Bilmodell m ORDER BY m.marke, m.modell, m.motorbeteckning", Bilmodell.class)
                .getResultList();
    }

    /** Bokar in en bil på en tid: en ny rad (regnr, tid_id) i kopplingstabellen bokning. */
    @Transactional
    public String boka(String regnr, int tidId) {
        Bil bil = hittaBil(regnr);
        Verkstadstid tid = hittaTid(tidId);
        String vem = bil.getAgare().getFornamn() + "s " + bil.getModell().getModell() + " (" + bil.getRegnr() + ")";
        if (bil.getTider().contains(tid)) {
            throw new Regelbrott(vem + " är redan bokad på " + tid.getRubrik() + ".");
        }
        // Listan i sidan visar bara bilar som passar. Kontrollen finns kvar för anrop vid sidan av den.
        if (!tid.passar(bil)) {
            throw new Regelbrott(bil.getModell().isEl()
                    ? vem + " är en elbil och har ingen motorolja att byta. Boka elbilsservice i stället."
                    : tid.getNamn() + " är bara för elbilar, och " + vem + " är en "
                            + bil.getModell().getDrivmedelText().toLowerCase() + "bil.");
        }
        long bokade = em.createQuery(
                        "SELECT COUNT(b) FROM Bil b JOIN b.tider t WHERE t.id = :tidId", Long.class)
                .setParameter("tidId", tidId)
                .getSingleResult();
        if (bokade >= tid.getMaxBilar()) {
            throw new Regelbrott(tid.getRubrik() + " är fullbokad (" + bokade + " av "
                    + tid.getMaxBilar() + " platser).");
        }
        bil.getTider().add(tid);
        em.flush();
        return vem + " är bokad på " + tid.getRubrik() + " för " + Prislista.kronor(prislista.pris(tid, bil)) + ".";
    }

    @Transactional
    public String avboka(String regnr, int tidId) {
        Bil bil = hittaBil(regnr);
        Verkstadstid tid = hittaTid(tidId);
        if (!bil.getTider().remove(tid)) {
            throw new Regelbrott(bil.getRegnr() + " har ingen bokning på " + tid.getRubrik() + ".");
        }
        em.flush();
        return bil.getRegnr() + " är avbokad från " + tid.getRubrik() + ".";
    }

    /** En ny rad i bil. Regnumret är primärnyckeln, så ett regnummer som redan finns stoppas av databasen. */
    @Transactional
    public String nyBil(String regnr, int modellId, int agareId, Integer arsmodell) {
        String nr = regnr == null ? "" : regnr.replaceAll("[\s-]", "").toUpperCase();
        if (nr.isEmpty()) {
            throw new Regelbrott("Skriv ett regnummer.");
        }
        Bilmodell modell = em.find(Bilmodell.class, modellId);
        if (modell == null) {
            throw new Regelbrott("Bilmodellen finns inte.");
        }
        Bil bil = new Bil(nr, modell, hittaAgare(agareId), arsmodell);
        em.persist(bil);
        em.flush();
        return bil.getBeskrivning() + " är registrerad på " + bil.getAgare().getNamn() + ".";
    }

    /** Tar bort en bil. Hibernate tar först bort bilens bokningar; servicebesök stoppas av FOREIGN KEY. */
    @Transactional
    public String taBortBil(String regnr) {
        Bil bil = hittaBil(regnr);
        int bokningar = bil.getTider().size();
        em.remove(bil);
        em.flush();
        return bil.getBeskrivning() + " är borttagen"
                + (bokningar > 0 ? ", och dess " + bokningar + (bokningar == 1 ? " bokning" : " bokningar") + " med den" : "")
                + ".";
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
    public String nyTid(String namn, String veckodag, LocalTime starttid, int maxBilar, BigDecimal pris,
                        int mekanikerId) {
        Mekaniker mekaniker = em.find(Mekaniker.class, mekanikerId);
        if (mekaniker == null) {
            throw new Regelbrott("Mekanikern finns inte.");
        }
        Verkstadstid tid = new Verkstadstid(tomTillNull(namn), veckodag, starttid, maxBilar, pris, mekaniker);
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

    private Bil hittaBil(String regnr) {
        Bil bil = regnr == null ? null : em.find(Bil.class, regnr);
        if (bil == null) {
            throw new Regelbrott("Bilen finns inte (regnr " + regnr + ").");
        }
        return bil;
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
