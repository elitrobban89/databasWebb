package se.databaser.system;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

/**
 * Fel från databasen när en SIDA läses (ändringar hanteras av {@link Utfor}). Går MySQL inte att
 * nå, oftast för att containern nyss startade, visas en sida som laddar om sig själv.
 */
@ControllerAdvice
public class Felhantering {

    private static final Logger LOG = LoggerFactory.getLogger(Felhantering.class);

    @ExceptionHandler({DataAccessException.class, PersistenceException.class, TransactionException.class})
    public ModelAndView databasFel(Exception e, HttpServletResponse svar) {
        if (DatabasFel.arAnslutningsfel(e)) {
            svar.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return new ModelAndView("startar");
        }
        LOG.warn("Databasfel", e);
        svar.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        ModelAndView mv = new ModelAndView("fel");
        mv.addObject("meddelande", DatabasFel.tolka(e));
        return mv;
    }
}
