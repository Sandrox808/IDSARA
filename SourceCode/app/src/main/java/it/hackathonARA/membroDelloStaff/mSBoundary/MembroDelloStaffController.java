package it.hackathonARA.membroDelloStaff.mSBoundary;

import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamRecord;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API REST comuni a tutto lo staff (Organizzatore, Giudice, Mentore), sotto {@code /api/staff}.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link MembroDelloStaffBoundary}.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>GET /hackathon</td><td>Visualizza hackathon assegnati</td></tr>
 *   <tr><td>GET /hackathon/{id}/sottomissioni</td><td>Visualizza sottomissioni</td></tr>
 *   <tr><td>GET /hackathon/{id}/team</td><td>Visualizza team iscritti</td></tr>
 * </table>
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/staff")
public class MembroDelloStaffController {

    private final MembroDelloStaffBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary dello staff
     */
    public MembroDelloStaffController(MembroDelloStaffBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Elenca gli hackathon a cui l'utente è assegnato.
     *
     * @principale UC Visualizza hackathon assegnati.
     * @param idUtente id dell'utente autenticato, dal token
     * @return gli hackathon assegnati
     */
    @GetMapping("/hackathon")
    public List<HackathonPubblicoRecord> visualizzaHackathonAssegnati(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente) {
        return boundary.visualizzaHackathonAssegnati(idUtente);
    }

    /**
     * Elenca le sottomissioni di un hackathon assegnato.
     *
     * @principale UC Visualizza sottomissioni.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return le sottomissioni con voto e giudizio
     */
    @GetMapping("/hackathon/{idHackathon}/sottomissioni")
    public List<SottomissioneRecord> visualizzaSottomissioni(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaSottomissioni(idUtente, idHackathon);
    }

    /**
     * Elenca i team iscritti a un hackathon assegnato.
     *
     * @principale UC Visualizza team iscritti.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @return i team iscritti
     */
    @GetMapping("/hackathon/{idHackathon}/team")
    public List<TeamRecord> visualizzaTeamIscritti(
            @RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente, @PathVariable int idHackathon) {
        return boundary.visualizzaTeamIscritti(idUtente, idHackathon);
    }
}
