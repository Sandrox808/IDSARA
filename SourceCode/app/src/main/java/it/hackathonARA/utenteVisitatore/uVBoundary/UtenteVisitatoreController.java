package it.hackathonARA.utenteVisitatore.uVBoundary;

import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.ServizioToken;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST del Visitatore, sotto {@code /api/pubblico}: non richiedono il token.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link UtenteVisitatoreBoundary}. L'accesso
 * restituisce anche il token JWT da usare per tutte le altre API.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>POST /registrazione</td><td>Registrazione</td></tr>
 *   <tr><td>POST /accesso</td><td>Accesso</td></tr>
 *   <tr><td>GET /hackathon</td><td>Consulta hackathon</td></tr>
 *   <tr><td>GET /hackathon/{id}</td><td>Consulta hackathon</td></tr>
 * </table>
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API_PUBBLICA)
public class UtenteVisitatoreController {

    private final UtenteVisitatoreBoundary boundary;
    private final ServizioToken servizioToken;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary      Boundary del Visitatore
     * @param servizioToken servizio che emette i token JWT
     */
    public UtenteVisitatoreController(UtenteVisitatoreBoundary boundary, ServizioToken servizioToken) {
        this.boundary = boundary;
        this.servizioToken = servizioToken;
    }

    /**
     * Corpo della richiesta di registrazione.
     *
     * @param nome         nome reale
     * @param nomePubblico nome mostrato agli altri utenti
     * @param mail         mail per l'accesso
     * @param password     password di almeno 8 caratteri
     */
    public record RichiestaRegistrazione(String nome, String nomePubblico, String mail, String password) {
    }

    /**
     * Corpo della richiesta di accesso.
     *
     * @param mail     mail dell'account
     * @param password password dell'account
     */
    public record RichiestaAccesso(String mail, String password) {
    }

    /**
     * Risposta all'accesso: il token e i dati dell'utente, così la CLI conosce subito il ruolo.
     *
     * @param token  token JWT da inviare come {@code Authorization: Bearer <token>}
     * @param utente dati pubblici dell'utente autenticato
     */
    public record RispostaAccesso(String token, UtenteInfoPubblicheRecord utente) {
    }

    /**
     * Registra un nuovo utente.
     *
     * @principale UC Registrazione.
     * @param corpo dati del nuovo utente
     * @return l'utente creato, con risposta 201
     */
    @PostMapping("/registrazione")
    @ResponseStatus(HttpStatus.CREATED)
    public UtenteInfoPubblicheRecord registrati(@RequestBody RichiestaRegistrazione corpo) {
        return boundary.registrati(corpo.nome(), corpo.nomePubblico(), corpo.mail(), corpo.password());
    }

    /**
     * Esegue l'accesso ed emette il token.
     *
     * @principale UC Accesso.
     * @param corpo mail e password
     * @return il token e i dati dell'utente
     */
    @PostMapping("/accesso")
    public RispostaAccesso accedi(@RequestBody RichiestaAccesso corpo) {
        UtenteInfoPubblicheRecord utente = boundary.accedi(corpo.mail(), corpo.password());
        return new RispostaAccesso(servizioToken.emetti(utente.id()), utente);
    }

    /**
     * Elenca tutti gli hackathon.
     *
     * @principale UC Consulta hackathon.
     * @return le informazioni pubbliche degli hackathon
     */
    @GetMapping("/hackathon")
    public List<HackathonPubblicoRecord> elencaHackathon() {
        return boundary.elencaHackathon();
    }

    /**
     * Mostra un hackathon.
     *
     * @principale UC Consulta hackathon.
     * @param idHackathon id dell'hackathon
     * @return le informazioni pubbliche dell'hackathon
     */
    @GetMapping("/hackathon/{idHackathon}")
    public HackathonPubblicoRecord visualizzaHackathon(@PathVariable int idHackathon) {
        return boundary.visualizzaHackathon(idHackathon);
    }
}
