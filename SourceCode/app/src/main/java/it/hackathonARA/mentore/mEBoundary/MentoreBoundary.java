package it.hackathonARA.mentore.mEBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.membroDelloStaff.mSControl.LogicaConsultazioneStaff;
import it.hackathonARA.mentore.mEControl.LogicaSegnalazione;
import it.hackathonARA.mentore.mEControl.LogicaSupporto;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Punto di ingresso delle operazioni del Mentore.
 * <p>
 * Ogni metodo riceve {@code idUtente}, l'id dell'utente autenticato, letto dal token JWT da
 * {@link MentoreController}. La consultazione delle sottomissioni è quella comune
 * allo staff: il Mentore è un membro dello staff.
 *
 * @bce Boundary
 */
@Component
public class MentoreBoundary {

    private final LogicaConsultazioneStaff logicaConsultazioneStaff;
    private final LogicaSupporto logicaSupporto;
    private final LogicaSegnalazione logicaSegnalazione;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaConsultazioneStaff consultazione delle sottomissioni
     * @param logicaSupporto           richieste di supporto e call
     * @param logicaSegnalazione       segnalazioni dei team
     */
    public MentoreBoundary(LogicaConsultazioneStaff logicaConsultazioneStaff, LogicaSupporto logicaSupporto,
                           LogicaSegnalazione logicaSegnalazione) {
        this.logicaConsultazioneStaff = logicaConsultazioneStaff;
        this.logicaSupporto = logicaSupporto;
        this.logicaSegnalazione = logicaSegnalazione;
    }

    /**
     * Elenca le sottomissioni dell'hackathon a cui il Mentore è assegnato.
     *
     * @principale UC Visualizza sottomissioni.
     * @param idUtente    id dell'utente autenticato, Mentore dell'hackathon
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
     * Elenca le richieste di supporto dei team dell'hackathon.
     *
     * @principale UC Visualizza richieste di supporto.
     * @param idUtente    id dell'utente autenticato, Mentore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @return le richieste, prima le aperte
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è un Mentore dell'hackathon
     */
    public List<RichiestaSupportoRecord> visualizzaRichiesteSupporto(int idUtente, int idHackathon) {
        return logicaSupporto.visualizzaRichieste(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Propone una call al team che ha chiesto supporto, prenotandola sul Calendar.
     *
     * @principale UC Proponi call.
     * @param idUtente    id dell'utente autenticato, Mentore dell'hackathon
     * @param idRichiesta id della richiesta di supporto
     * @param dataOra     data e ora della call
     * @return la call prenotata, con il link
     * @throws DatiNonValidiException           se un id o la data non sono validi
     * @throws RisorsaNonTrovataException       se la richiesta non esiste
     * @throws OperazioneNonConsentitaException se la proposta non è consentita
     */
    public CallSupportoRecord proponiCall(int idUtente, int idRichiesta, OffsetDateTime dataOra) {
        return logicaSupporto.proponiCall(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idRichiesta, "id richiesta"),
                ValidazioneInput.richiediDataOra(dataOra, "data e ora della call"));
    }

    /**
     * Segnala un team all'Organizzatore dell'hackathon.
     *
     * @principale UC Segnala team.
     * @param idUtente    id dell'utente autenticato, Mentore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team segnalato
     * @param descrizione motivo della segnalazione, massimo 2000 caratteri
     * @return l'id della segnalazione
     * @throws DatiNonValidiException           se un id o la descrizione non sono validi
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste o il team non è iscritto
     * @throws OperazioneNonConsentitaException se la segnalazione non è consentita
     */
    public int segnalaTeam(int idUtente, int idHackathon, int idTeam, String descrizione) {
        return logicaSegnalazione.segnalaTeam(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediId(idTeam, "id team"),
                ValidazioneInput.richiediTesto(descrizione, "descrizione", ValidazioneInput.LUNGHEZZA_DESCRIZIONE));
    }
}
