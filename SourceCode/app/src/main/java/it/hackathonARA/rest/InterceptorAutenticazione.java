package it.hackathonARA.rest;

import it.hackathonARA.condiviso.eccezioni.CredenzialiNonValideException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Controlla il token JWT di ogni richiesta alle API riservate agli utenti registrati.
 * <p>
 * Legge l'intestazione {@code Authorization: Bearer <token>}, verifica il token con
 * {@link ServizioToken} e salva l'id dell'utente nell'attributo {@link #ID_UTENTE} della
 * richiesta. I controller lo ricevono con {@code @RequestAttribute} e lo passano alle
 * Boundary, che prima lo ricevevano dal chiamante.
 * <p>
 * Un'eccezione lanciata qui passa dal {@link GestoreErrori}, come quelle dei controller.
 *
 * @bce Boundary
 */
@Component
public class InterceptorAutenticazione implements HandlerInterceptor {

    /** Nome dell'attributo della richiesta che contiene l'id dell'utente autenticato. */
    public static final String ID_UTENTE = "hackhub.idUtente";

    private static final String PREFISSO = "Bearer ";

    private final ServizioToken servizioToken;

    /**
     * Crea l'interceptor. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param servizioToken servizio di verifica dei token
     */
    public InterceptorAutenticazione(ServizioToken servizioToken) {
        this.servizioToken = servizioToken;
    }

    /**
     * Verifica il token prima che la richiesta arrivi al controller.
     *
     * @principale Autenticazione di ogni richiesta REST.
     * @param richiesta richiesta HTTP
     * @param risposta  risposta HTTP
     * @param handler   controller che gestirà la richiesta
     * @return sempre {@code true}: se il token non è valido viene lanciata un'eccezione
     * @throws CredenzialiNonValideException se il token manca, è alterato o è scaduto
     */
    @Override
    public boolean preHandle(HttpServletRequest richiesta, HttpServletResponse risposta, Object handler) {
        String intestazione = richiesta.getHeader(HttpHeaders.AUTHORIZATION);
        if (intestazione == null || !intestazione.startsWith(PREFISSO)) {
            throw new CredenzialiNonValideException("Accesso richiesto: manca il token di autenticazione.");
        }
        int idUtente = servizioToken.verifica(intestazione.substring(PREFISSO.length()).strip());
        richiesta.setAttribute(ID_UTENTE, idUtente);
        return true;
    }
}
