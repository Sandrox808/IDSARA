package it.hackathonARA.giudice.gIBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.giudice.gIControl.LogicaValutazione;
import it.hackathonARA.membroDelloStaff.mSControl.LogicaConsultazioneStaff;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni del Giudice.
 * <p>
 * Ogni metodo riceve {@code idUtente}, l'id dell'utente autenticato, letto dal token JWT da
 * {@link GiudiceController}. La consultazione delle sottomissioni è quella comune
 * allo staff ({@link LogicaConsultazioneStaff}): il Giudice è un membro dello staff.
 *
 * @bce Boundary
 */
@Component
public class GiudiceBoundary {

    private final LogicaConsultazioneStaff logicaConsultazioneStaff;
    private final LogicaValutazione logicaValutazione;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaConsultazioneStaff consultazione delle sottomissioni
     * @param logicaValutazione        valutazione delle sottomissioni
     */
    public GiudiceBoundary(LogicaConsultazioneStaff logicaConsultazioneStaff, LogicaValutazione logicaValutazione) {
        this.logicaConsultazioneStaff = logicaConsultazioneStaff;
        this.logicaValutazione = logicaValutazione;
    }

    /**
     * Elenca tutte le sottomissioni dell'hackathon assegnato al Giudice.
     *
     * @principale UC Visualizza sottomissioni.
     * @param idUtente    id dell'utente autenticato, Giudice dell'hackathon
     * @param idHackathon id dell'hackathon
     * @return le sottomissioni dei team
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è nello staff dell'hackathon
     */
    public List<SottomissioneRecord> visualizzaSottomissioni(int idUtente, int idHackathon) {
        return logicaConsultazioneStaff.visualizzaSottomissioni(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Valuta la sottomissione di un team con un voto e un breve giudizio scritto.
     *
     * @principale UC Valuta sottomissione.
     * @param idUtente    id dell'utente autenticato, Giudice dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team
     * @param voto        punteggio da 0 a 10
     * @param giudizio    breve giudizio scritto, massimo 2000 caratteri
     * @throws DatiNonValidiException           se un id, il voto o il giudizio non sono validi
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste o il team non ha consegnato
     * @throws OperazioneNonConsentitaException se la valutazione non è consentita
     */
    public void valutaSottomissione(int idUtente, int idHackathon, int idTeam, int voto, String giudizio) {
        logicaValutazione.valutaSottomissione(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediId(idTeam, "id team"),
                ValidazioneInput.richiediVoto(voto),
                ValidazioneInput.richiediTesto(giudizio, "giudizio", ValidazioneInput.LUNGHEZZA_GIUDIZIO));
    }
}
