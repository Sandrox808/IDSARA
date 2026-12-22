package it.hackathonARA.membroDelloStaff.mSBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.membroDelloStaff.mSControl.LogicaConsultazioneStaff;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteVisitatore.uVControl.LogicaConsultazioneHackathon;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni comuni a tutto lo staff (Organizzatore, Giudice, Mentore).
 * <p>
 * Ogni metodo che riguarda dati riservati riceve {@code idUtente}, l'id dell'utente
 * autenticato, letto dal token JWT da {@link MembroDelloStaffController}.
 *
 * @bce Boundary
 */
@Component
public class MembroDelloStaffBoundary {

    private final LogicaConsultazioneHackathon logicaConsultazioneHackathon;
    private final LogicaConsultazioneStaff logicaConsultazioneStaff;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaConsultazioneHackathon consultazione pubblica di tutti gli hackathon
     * @param logicaConsultazioneStaff     consultazioni riservate allo staff
     */
    public MembroDelloStaffBoundary(LogicaConsultazioneHackathon logicaConsultazioneHackathon,
                                    LogicaConsultazioneStaff logicaConsultazioneStaff) {
        this.logicaConsultazioneHackathon = logicaConsultazioneHackathon;
        this.logicaConsultazioneStaff = logicaConsultazioneStaff;
    }

    /**
     * Elenca tutti gli hackathon presenti nel sistema.
     *
     * @principale UC Consulta hackathon.
     * @return le informazioni pubbliche di tutti gli hackathon
     */
    public List<HackathonPubblicoRecord> elencaHackathon() {
        return logicaConsultazioneHackathon.elencaHackathon();
    }

    /**
     * Elenca gli hackathon a cui l'utente è assegnato come staff.
     *
     * @principale UC Visualizza hackathon assegnati.
     * @param idUtente id dell'utente autenticato
     * @return gli hackathon assegnati
     * @throws DatiNonValidiException           se l'id non è valido
     * @throws RisorsaNonTrovataException       se l'utente non esiste
     * @throws OperazioneNonConsentitaException se l'utente non fa parte dello staff
     */
    public List<HackathonPubblicoRecord> visualizzaHackathonAssegnati(int idUtente) {
        return logicaConsultazioneStaff.visualizzaHackathonAssegnati(ValidazioneInput.richiediId(idUtente, "id utente"));
    }

    /**
     * Elenca le sottomissioni dei team di un hackathon a cui l'utente è assegnato.
     *
     * @principale UC Visualizza sottomissioni.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return le sottomissioni dell'hackathon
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
     * Elenca i team iscritti a un hackathon a cui l'utente è assegnato.
     *
     * @principale UC Visualizza team iscritti.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return i team iscritti, in ordine alfabetico
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è nello staff dell'hackathon
     */
    public List<TeamRecord> visualizzaTeamIscritti(int idUtente, int idHackathon) {
        return logicaConsultazioneStaff.visualizzaTeamIscritti(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }
}
