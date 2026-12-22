package it.hackathonARA.mentore.mEBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import it.hackathonARA.rest.RispostaId;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * API REST del Mentore, sotto {@code /api/mentore}.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link MentoreBoundary}. Sottomissioni e team
 * iscritti si leggono con le API comuni dello staff, sotto {@code /api/staff}.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>GET /hackathon/{id}/richieste</td><td>Visualizza richieste di supporto</td></tr>
 *   <tr><td>POST /richieste/{id}/call</td><td>Proponi call</td></tr>
 *   <tr><td>POST /hackathon/{id}/segnalazioni</td><td>Segnala team</td></tr>
 * </table>
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/mentore")
public class MentoreController {

    private final MentoreBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary del Mentore
     */
    public MentoreController(MentoreBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Corpo della proposta di call.
     *
     * @param dataOra data e ora della call, in formato ISO-8601 con fuso orario
     */
    public record RichiestaCall(OffsetDateTime dataOra) {
    }

    /**
     * Corpo della segnalazione.
     *
     * @param idTeam      id del team segnalato
     * @param descrizione motivo della segnalazione
     */
    public record RichiestaSegnalazione(Integer idTeam, String descrizione) {
    }

    /**
     * Elenca le richieste di supporto di un hackathon a cui il Mentore è assegnato.
     *
     * @principale UC Visualizza richieste di supporto.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return le richieste, prima le aperte
     */
    @GetMapping("/hackathon/{idHackathon}/richieste")
    public List<RichiestaSupportoRecord> visualizzaRichieste(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaRichiesteSupporto(idUtente, idHackathon);
    }

    /**
     * Propone una call per una richiesta di supporto, prenotandola sul Calendar.
     *
     * @principale UC Proponi call.
     * @param idUtente   id dell'utente autenticato, dal token
     * @param idRichiesta id della richiesta di supporto
     * @param corpo      data e ora della call
     * @return la call creata con il link, con risposta 201
     */
    @PostMapping("/richieste/{idRichiesta}/call")
    @ResponseStatus(HttpStatus.CREATED)
    public CallSupportoRecord proponiCall(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                          @PathVariable int idRichiesta, @RequestBody RichiestaCall corpo) {
        return boundary.proponiCall(idUtente, idRichiesta, corpo.dataOra());
    }

    /**
     * Segnala all'Organizzatore un team che non rispetta il regolamento.
     *
     * @principale UC Segnala team.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       team e motivo
     * @return l'id della segnalazione, con risposta 201
     */
    @PostMapping("/hackathon/{idHackathon}/segnalazioni")
    @ResponseStatus(HttpStatus.CREATED)
    public RispostaId segnalaTeam(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                  @PathVariable int idHackathon, @RequestBody RichiestaSegnalazione corpo) {
        return new RispostaId(boundary.segnalaTeam(idUtente, idHackathon,
                ValidazioneInput.richiediNumero(corpo.idTeam(), "idTeam"), corpo.descrizione()));
    }
}
