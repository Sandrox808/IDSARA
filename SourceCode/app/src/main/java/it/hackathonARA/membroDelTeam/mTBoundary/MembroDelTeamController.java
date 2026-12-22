package it.hackathonARA.membroDelTeam.mTBoundary;

import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamDettaglioRecord;
import it.hackathonARA.rest.RispostaId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST del Membro del Team, sotto {@code /api/team}: richiedono il token.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link MembroDelTeamBoundary}.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>GET /mio</td><td>Visualizza il proprio team</td></tr>
 *   <tr><td>GET /hackathon</td><td>Consulta hackathon iscritti</td></tr>
 *   <tr><td>POST /hackathon/{id}/iscrizione</td><td>Iscrivi team</td></tr>
 *   <tr><td>POST /hackathon/{id}/sottomissione</td><td>Invia sottomissione</td></tr>
 *   <tr><td>PUT /hackathon/{id}/sottomissione</td><td>Aggiorna sottomissione</td></tr>
 *   <tr><td>GET /hackathon/{id}/sottomissione</td><td>Visualizza sottomissione</td></tr>
 *   <tr><td>POST /hackathon/{id}/richieste</td><td>Invia richiesta di supporto</td></tr>
 *   <tr><td>GET /hackathon/{id}/richieste</td><td>Visualizza richieste di supporto</td></tr>
 *   <tr><td>GET /hackathon/{id}/call</td><td>Visualizza call di supporto</td></tr>
 * </table>
 * L'elenco di tutti gli hackathon è quello pubblico, {@code GET /api/pubblico/hackathon}.
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/team")
public class MembroDelTeamController {

    private final MembroDelTeamBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary del Membro del Team
     */
    public MembroDelTeamController(MembroDelTeamBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Corpo della richiesta di invio o aggiornamento della sottomissione.
     *
     * @param contenuto contenuto della consegna, per esempio il link al repository
     */
    public record RichiestaSottomissione(String contenuto) {
    }

    /**
     * Corpo della richiesta di supporto.
     *
     * @param descrizione descrizione del problema
     */
    public record RichiestaSupporto(String descrizione) {
    }

    /**
     * Mostra il team dell'utente con i suoi membri.
     *
     * @principale UC Visualizza il proprio team.
     * @param idUtente id dell'utente autenticato, dal token
     * @return il team con i membri
     */
    @GetMapping("/mio")
    public TeamDettaglioRecord visualizzaMioTeam(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaMioTeam(idUtente);
    }

    /**
     * Elenca gli hackathon a cui il team è iscritto.
     *
     * @principale UC Consulta hackathon iscritti.
     * @param idUtente id dell'utente autenticato, dal token
     * @return gli hackathon iscritti
     */
    @GetMapping("/hackathon")
    public List<HackathonPubblicoRecord> visualizzaHackathonIscritti(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaHackathonIscritti(idUtente);
    }

    /**
     * Iscrive il team a un hackathon.
     *
     * @principale UC Iscrivi team.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     */
    @PostMapping("/hackathon/{idHackathon}/iscrizione")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void iscriviTeam(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                            @PathVariable int idHackathon) {
        boundary.iscriviTeam(idUtente, idHackathon);
    }

    /**
     * Consegna la sottomissione del team.
     *
     * @principale UC Invia sottomissione.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       contenuto della consegna
     */
    @PostMapping("/hackathon/{idHackathon}/sottomissione")
    @ResponseStatus(HttpStatus.CREATED)
    public void inviaSottomissione(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                   @PathVariable int idHackathon, @RequestBody RichiestaSottomissione corpo) {
        boundary.inviaSottomissione(idUtente, idHackathon, corpo.contenuto());
    }

    /**
     * Aggiorna la sottomissione già consegnata.
     *
     * @principale UC Aggiorna sottomissione.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       nuovo contenuto
     */
    @PutMapping("/hackathon/{idHackathon}/sottomissione")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void aggiornaSottomissione(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                      @PathVariable int idHackathon, @RequestBody RichiestaSottomissione corpo) {
        boundary.aggiornaSottomissione(idUtente, idHackathon, corpo.contenuto());
    }

    /**
     * Mostra la sottomissione del team, con voto e giudizio se già valutata.
     *
     * @principale UC Visualizza sottomissione.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return la sottomissione
     */
    @GetMapping("/hackathon/{idHackathon}/sottomissione")
    public SottomissioneRecord visualizzaSottomissione(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                                       @PathVariable int idHackathon) {
        return boundary.visualizzaSottomissione(idUtente, idHackathon);
    }

    /**
     * Invia una richiesta di supporto ai Mentori dell'hackathon.
     *
     * @principale UC Invia richiesta di supporto.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       descrizione del problema
     * @return l'id della richiesta, con risposta 201
     */
    @PostMapping("/hackathon/{idHackathon}/richieste")
    @ResponseStatus(HttpStatus.CREATED)
    public RispostaId inviaRichiestaSupporto(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                             @PathVariable int idHackathon, @RequestBody RichiestaSupporto corpo) {
        return new RispostaId(boundary.inviaRichiestaSupporto(idUtente, idHackathon, corpo.descrizione()));
    }

    /**
     * Elenca le richieste di supporto del team per un hackathon.
     *
     * @principale UC Visualizza richieste di supporto (team).
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return le richieste del team
     */
    @GetMapping("/hackathon/{idHackathon}/richieste")
    public List<RichiestaSupportoRecord> visualizzaRichiesteSupporto(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaRichiesteSupporto(idUtente, idHackathon);
    }

    /**
     * Elenca le call proposte dai Mentori al team.
     *
     * @principale UC Visualizza call di supporto.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return le call con data e link
     */
    @GetMapping("/hackathon/{idHackathon}/call")
    public List<CallSupportoRecord> visualizzaCallSupporto(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaCallSupporto(idUtente, idHackathon);
    }
}
