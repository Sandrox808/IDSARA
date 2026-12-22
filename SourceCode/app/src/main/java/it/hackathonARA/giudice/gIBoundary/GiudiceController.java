package it.hackathonARA.giudice.gIBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.rest.ConfigurazioneWeb;
import it.hackathonARA.rest.InterceptorAutenticazione;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST del Giudice, sotto {@code /api/giudice}.
 * <p>
 * Traduce le richieste HTTP in chiamate a {@link GiudiceBoundary}. Le sottomissioni da
 * valutare si leggono con l'API comune dello staff, {@code GET /api/staff/hackathon/{id}/sottomissioni}.
 *
 * <table>
 *   <caption>Endpoint</caption>
 *   <tr><th>Metodo e indirizzo</th><th>Caso d'uso</th></tr>
 *   <tr><td>PUT /hackathon/{id}/sottomissioni/{idTeam}/valutazione</td><td>Valuta sottomissione</td></tr>
 * </table>
 * Si usa PUT perché la valutazione si può correggere: ripetere la richiesta la sovrascrive.
 *
 * @bce Boundary
 */
@RestController
@RequestMapping(ConfigurazioneWeb.API + "/giudice")
public class GiudiceController {

    private final GiudiceBoundary boundary;

    /**
     * Crea il controller. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param boundary Boundary del Giudice
     */
    public GiudiceController(GiudiceBoundary boundary) {
        this.boundary = boundary;
    }

    /**
     * Corpo della valutazione.
     *
     * @param voto     voto da 0 a 10
     * @param giudizio breve giudizio scritto
     */
    public record RichiestaValutazione(Integer voto, String giudizio) {
    }

    /**
     * Assegna o corregge voto e giudizio di una sottomissione.
     *
     * @principale UC Valuta sottomissione.
     * @param idUtente    id dell'utente autenticato, dal token
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team che ha consegnato
     * @param corpo       voto e giudizio
     */
    @PutMapping("/hackathon/{idHackathon}/sottomissioni/{idTeam}/valutazione")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void valutaSottomissione(@RequestAttribute(InterceptorAutenticazione.ID_UTENTE) int idUtente,
                                    @PathVariable int idHackathon, @PathVariable int idTeam,
                                    @RequestBody RichiestaValutazione corpo) {
        boundary.valutaSottomissione(idUtente, idHackathon, idTeam,
                ValidazioneInput.richiediNumero(corpo.voto(), "voto"), corpo.giudizio());
    }
}
