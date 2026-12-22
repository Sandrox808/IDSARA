package it.hackathonARA.organizzatore.oRBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.mentore.mEEntity.SegnalazioneRecord;
import it.hackathonARA.organizzatore.oRControl.DatiNuovoHackathon;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import it.hackathonARA.team.tEntity.TeamRecord;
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

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * API REST dell'Organizzatore, sotto {@code /api/organizzatore}.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link OrganizzatoreBoundary}. Gli hackathon
 * organizzati, le sottomissioni e i team iscritti si leggono con le API comuni dello staff.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>POST /hackathon</td><td>Crea hackathon</td></tr>
 *   <tr><td>POST /hackathon/{id}/mentori</td><td>Aggiungi mentore</td></tr>
 *   <tr><td>POST /hackathon/{id}/avanzamento</td><td>Avanza stato</td></tr>
 *   <tr><td>POST /hackathon/{id}/vincitore</td><td>Proclama vincitore</td></tr>
 *   <tr><td>GET /hackathon/{id}/segnalazioni</td><td>Visualizza segnalazioni</td></tr>
 *   <tr><td>POST /segnalazioni/{id}/gestione</td><td>Gestisci segnalazione</td></tr>
 * </table>
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/organizzatore")
public class OrganizzatoreController {

    private final OrganizzatoreBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary dell'Organizzatore
     */
    public OrganizzatoreController(OrganizzatoreBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Corpo della richiesta di creazione: gli stessi campi di {@link DatiNuovoHackathon}, ma con la
     * dimensione del team come {@code Integer}. Così un campo mancante arriva al Builder, che
     * riporta tutti gli errori insieme, invece di far fallire la lettura del JSON.
     *
     * @param nome                  nome dell'hackathon
     * @param regolamento           regolamento
     * @param dataFineIscrizione    scadenza delle iscrizioni
     * @param dataInizio            data e ora di inizio
     * @param dataFine              data e ora di fine
     * @param luogo                 luogo di svolgimento
     * @param premio                premio in euro
     * @param dimensioneTeamMassima numero massimo di membri per team
     * @param mailGiudice           mail del Giudice
     * @param mailMentori           mail dei Mentori
     */
    public record RichiestaHackathon(String nome, String regolamento, OffsetDateTime dataFineIscrizione,
                                     OffsetDateTime dataInizio, OffsetDateTime dataFine, String luogo,
                                     BigDecimal premio, Integer dimensioneTeamMassima, String mailGiudice,
                                     List<String> mailMentori) {

        /**
         * Converte il corpo nei dati attesi dalla Boundary. Una dimensione mancante diventa 0,
         * che il Builder rifiuta con il suo messaggio.
         *
         * @supporto Conversione.
         * @return i dati del nuovo hackathon
         */
        DatiNuovoHackathon comeDati() {
            return new DatiNuovoHackathon(nome, regolamento, dataFineIscrizione, dataInizio, dataFine, luogo,
                    premio, dimensioneTeamMassima == null ? 0 : dimensioneTeamMassima, mailGiudice, mailMentori);
        }
    }

    /**
     * Corpo della richiesta di aggiunta di un Mentore.
     *
     * @param mail mail dell'utente da aggiungere come Mentore
     */
    public record RichiestaMentore(String mail) {
    }

    /**
     * Corpo della proclamazione.
     *
     * @param idTeam id del team vincitore
     */
    public record RichiestaVincitore(Integer idTeam) {
    }

    /**
     * Risposta all'avanzamento di stato.
     *
     * @param stato nuovo stato dell'hackathon
     */
    public record RispostaStato(StatoHackathon stato) {
    }

    /**
     * Crea un hackathon. Il corpo JSON ha gli stessi campi di {@link DatiNuovoHackathon}.
     *
     * @principale UC Crea hackathon.
     * @param idUtente id dell'utente autenticato, dal token
     * @param corpo    dati del nuovo hackathon
     * @return l'hackathon creato, con risposta 201
     */
    @PostMapping("/hackathon")
    @ResponseStatus(HttpStatus.CREATED)
    public HackathonPubblicoRecord creaHackathon(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                                 @RequestBody RichiestaHackathon corpo) {
        return boundary.creaHackathon(idUtente, corpo.comeDati());
    }

    /**
     * Aggiunge un Mentore a un hackathon.
     *
     * @principale UC Aggiungi mentore.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       mail del Mentore
     * @return il nuovo Mentore, con risposta 201
     */
    @PostMapping("/hackathon/{idHackathon}/mentori")
    @ResponseStatus(HttpStatus.CREATED)
    public UtenteInfoPubblicheRecord aggiungiMentore(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                                     @PathVariable int idHackathon, @RequestBody RichiestaMentore corpo) {
        return boundary.aggiungiMentore(idUtente, idHackathon, corpo.mail());
    }

    /**
     * Fa avanzare l'hackathon allo stato successivo.
     *
     * @principale UC Avanza stato.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return il nuovo stato
     */
    @PostMapping("/hackathon/{idHackathon}/avanzamento")
    public RispostaStato avanzaStato(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                     @PathVariable int idHackathon) {
        return new RispostaStato(boundary.avanzaStato(idUtente, idHackathon));
    }

    /**
     * Proclama il vincitore e conclude l'hackathon.
     *
     * @principale UC Proclama vincitore.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param corpo       team vincitore
     * @return il team vincitore
     */
    @PostMapping("/hackathon/{idHackathon}/vincitore")
    public TeamRecord proclamaVincitore(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                        @PathVariable int idHackathon, @RequestBody RichiestaVincitore corpo) {
        return boundary.proclamaVincitore(idUtente, idHackathon,
                ValidazioneInput.richiediNumero(corpo.idTeam(), "idTeam"));
    }

    /**
     * Elenca le segnalazioni di un hackathon organizzato.
     *
     * @principale UC Visualizza segnalazioni.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return le segnalazioni, prima le aperte
     */
    @GetMapping("/hackathon/{idHackathon}/segnalazioni")
    public List<SegnalazioneRecord> visualizzaSegnalazioni(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaSegnalazioni(idUtente, idHackathon);
    }

    /**
     * Segna una segnalazione come gestita.
     *
     * @principale UC Gestisci segnalazione.
     * @param idUtente       id dell'utente autenticato, dal token
     * @param idSegnalazione id della segnalazione
     */
    @PostMapping("/segnalazioni/{idSegnalazione}/gestione")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void gestisciSegnalazione(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                     @PathVariable int idSegnalazione) {
        boundary.gestisciSegnalazione(idUtente, idSegnalazione);
    }
}
