package it.hackathonARA.utenteRegistrato.uRBoundary;

import it.hackathonARA.hackathon.hEntity.HackathonDettaglioRecord;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import it.hackathonARA.rest.RispostaId;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST dell'Utente Registrato, sotto {@code /api/utente}: richiedono il token.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link UtenteRegistratoBoundary}; l'id dell'utente
 * arriva dal token, tramite {@link InterceptorAutenticazione}.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>GET /profilo</td><td>Visualizza profilo</td></tr>
 *   <tr><td>POST /team</td><td>Crea team</td></tr>
 *   <tr><td>POST /inviti</td><td>Invita utente</td></tr>
 *   <tr><td>GET /inviti</td><td>Visualizza inviti</td></tr>
 *   <tr><td>POST /inviti/{id}/accetta</td><td>Accetta invito</td></tr>
 *   <tr><td>POST /inviti/{id}/rifiuta</td><td>Rifiuta invito</td></tr>
 *   <tr><td>GET /hackathon/{id}</td><td>Consulta dettaglio hackathon</td></tr>
 *   <tr><td>GET /notifiche</td><td>Visualizza notifiche</td></tr>
 * </table>
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/utente")
public class UtenteRegistratoController {

    private final UtenteRegistratoBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary dell'Utente Registrato
     */
    public UtenteRegistratoController(UtenteRegistratoBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Corpo della richiesta di creazione di un team.
     *
     * @param nome nome del team
     */
    public record RichiestaTeam(String nome) {
    }

    /**
     * Corpo della richiesta di invito.
     *
     * @param mail mail dell'utente da invitare
     */
    public record RichiestaInvito(String mail) {
    }

    /**
     * Mostra il profilo dell'utente autenticato.
     *
     * @principale UC Visualizza profilo.
     * @param idUtente id dell'utente autenticato, dal token
     * @return id, ruolo, nome pubblico e mail
     */
    @GetMapping("/profilo")
    public UtenteInfoPubblicheRecord visualizzaProfilo(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaProfilo(idUtente);
    }

    /**
     * Crea un team con l'utente come primo membro.
     *
     * @principale UC Crea team.
     * @param idUtente id dell'utente autenticato, dal token
     * @param corpo    nome del team
     * @return il team creato, con risposta 201
     */
    @PostMapping("/team")
    @ResponseStatus(HttpStatus.CREATED)
    public TeamRecord creaTeam(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                               @RequestBody RichiestaTeam corpo) {
        return boundary.creaTeam(idUtente, corpo.nome());
    }

    /**
     * Invita un utente nel proprio team.
     *
     * @principale UC Invita utente.
     * @param idUtente id dell'utente autenticato, dal token
     * @param corpo    mail dell'invitato
     * @return l'id dell'invito, con risposta 201
     */
    @PostMapping("/inviti")
    @ResponseStatus(HttpStatus.CREATED)
    public RispostaId invitaUtente(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                   @RequestBody RichiestaInvito corpo) {
        return new RispostaId(boundary.invitaUtente(idUtente, corpo.mail()));
    }

    /**
     * Elenca gli inviti ricevuti.
     *
     * @principale UC Visualizza inviti.
     * @param idUtente id dell'utente autenticato, dal token
     * @return gli inviti ricevuti
     */
    @GetMapping("/inviti")
    public List<InvitoRecord> visualizzaInviti(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaInvitiRicevuti(idUtente);
    }

    /**
     * Accetta un invito ed entra nel team.
     *
     * @principale UC Accetta invito.
     * @param idUtente id dell'utente autenticato, dal token
     * @param idInvito id dell'invito
     * @return il team in cui l'utente è entrato
     */
    @PostMapping("/inviti/{idInvito}/accetta")
    public TeamRecord accettaInvito(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                    @PathVariable int idInvito) {
        return boundary.accettaInvito(idUtente, idInvito);
    }

    /**
     * Rifiuta un invito.
     *
     * @principale UC Rifiuta invito.
     * @param idUtente id dell'utente autenticato, dal token
     * @param idInvito id dell'invito
     */
    @PostMapping("/inviti/{idInvito}/rifiuta")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void rifiutaInvito(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                              @PathVariable int idInvito) {
        boundary.rifiutaInvito(idUtente, idInvito);
    }

    /**
     * Mostra tutte le informazioni di un hackathon.
     *
     * @principale UC Consulta dettaglio hackathon.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return il dettaglio dell'hackathon
     */
    @GetMapping("/hackathon/{idHackathon}")
    public HackathonDettaglioRecord visualizzaDettaglio(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                                        @PathVariable int idHackathon) {
        return boundary.visualizzaDettaglioHackathon(idUtente, idHackathon);
    }

    /**
     * Mostra le notifiche e le segna come lette.
     *
     * @principale UC Visualizza notifiche.
     * @param idUtente id dell'utente autenticato, dal token
     * @return le notifiche, dalla più recente
     */
    @GetMapping("/notifiche")
    public List<NotificaRecord> visualizzaNotifiche(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaNotifiche(idUtente);
    }
}
