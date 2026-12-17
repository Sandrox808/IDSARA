package it.hackathonARA.membroDelTeam.mTBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.membroDelTeam.mTControl.LogicaIscrizioneHackathon;
import it.hackathonARA.membroDelTeam.mTControl.LogicaMioTeam;
import it.hackathonARA.membroDelTeam.mTControl.LogicaSottomissione;
import it.hackathonARA.sottomissione.sEntity.SottomissioneRecord;
import it.hackathonARA.team.tEntity.TeamDettaglioRecord;
import it.hackathonARA.utenteVisitatore.uVControl.LogicaConsultazioneHackathon;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni del Membro del Team.
 * <p>
 * Ogni metodo riceve {@code idUtente}, l'id dell'utente autenticato, che con le API
 * REST verrà letto dal token JWT. Le operazioni dell'Utente Registrato (inviti,
 * dettaglio hackathon) restano in
 * {@link it.hackathonARA.utenteRegistrato.uRBoundary.UtenteRegistratoBoundary}.
 *
 * @bce Boundary
 */
@Component
public class MembroDelTeamBoundary {

    private final LogicaConsultazioneHackathon logicaConsultazione;
    private final LogicaIscrizioneHackathon logicaIscrizione;
    private final LogicaSottomissione logicaSottomissione;
    private final LogicaMioTeam logicaMioTeam;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaConsultazione logica di consultazione degli hackathon
     * @param logicaIscrizione    logica di iscrizione del team
     * @param logicaSottomissione logica delle sottomissioni
     * @param logicaMioTeam       logica di consultazione del proprio team
     */
    public MembroDelTeamBoundary(LogicaConsultazioneHackathon logicaConsultazione,
                                 LogicaIscrizioneHackathon logicaIscrizione,
                                 LogicaSottomissione logicaSottomissione,
                                 LogicaMioTeam logicaMioTeam) {
        this.logicaConsultazione = logicaConsultazione;
        this.logicaIscrizione = logicaIscrizione;
        this.logicaSottomissione = logicaSottomissione;
        this.logicaMioTeam = logicaMioTeam;
    }

    /**
     * Elenca tutti gli hackathon del sistema, in qualunque stato.
     *
     * @principale UC Consulta hackathon (VisualizzaEventi negli appunti).
     * @return gli hackathon ordinati per data di inizio
     */
    public List<HackathonPubblicoRecord> visualizzaHackathon() {
        return logicaConsultazione.elencaHackathon();
    }

    /**
     * Elenca gli hackathon a cui è iscritto il proprio team.
     *
     * @principale UC Consulta hackathon iscritti (VisualizzaEventiAttivi negli appunti).
     * @param idUtente id dell'utente autenticato
     * @return gli hackathon a cui il team è iscritto
     * @throws OperazioneNonConsentitaException se l'utente non è in un team
     */
    public List<HackathonPubblicoRecord> visualizzaHackathonIscritti(int idUtente) {
        return logicaIscrizione.visualizzaHackathonIscritti(ValidazioneInput.richiediId(idUtente, "id utente"));
    }

    /**
     * Iscrive il proprio team a un hackathon.
     *
     * @principale UC Iscrivi team.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @throws DatiNonValidiException           se un id non è positivo
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'iscrizione non è consentita
     *                                          (vedi {@link LogicaIscrizioneHackathon})
     */
    public void iscriviTeam(int idUtente, int idHackathon) {
        logicaIscrizione.iscriviTeam(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Invia la sottomissione del team per un hackathon.
     *
     * @principale UC Invia sottomissione.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @param contenuto   contenuto della consegna, massimo 10.000 caratteri
     * @throws DatiNonValidiException           se il contenuto è vuoto o troppo lungo
     * @throws OperazioneNonConsentitaException se l'invio non è consentito (vedi {@link LogicaSottomissione})
     */
    public void inviaSottomissione(int idUtente, int idHackathon, String contenuto) {
        logicaSottomissione.inviaSottomissione(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediTesto(contenuto, "contenuto", ValidazioneInput.LUNGHEZZA_SOTTOMISSIONE));
    }

    /**
     * Aggiorna la sottomissione del team, finché la scadenza non è passata.
     *
     * @principale UC Aggiorna sottomissione.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @param contenuto   nuovo contenuto della consegna, massimo 10.000 caratteri
     * @throws DatiNonValidiException           se il contenuto è vuoto o troppo lungo
     * @throws RisorsaNonTrovataException       se il team non ha ancora inviato una sottomissione
     * @throws OperazioneNonConsentitaException se l'aggiornamento non è consentito
     */
    public void aggiornaSottomissione(int idUtente, int idHackathon, String contenuto) {
        logicaSottomissione.aggiornaSottomissione(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediTesto(contenuto, "contenuto", ValidazioneInput.LUNGHEZZA_SOTTOMISSIONE));
    }

    /**
     * Mostra la sottomissione del team per un hackathon.
     *
     * @principale UC Visualizza sottomissione.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return la sottomissione del team
     * @throws RisorsaNonTrovataException       se il team non ha ancora inviato una sottomissione
     * @throws OperazioneNonConsentitaException se il team non è iscritto all'hackathon
     */
    public SottomissioneRecord visualizzaSottomissione(int idUtente, int idHackathon) {
        return logicaSottomissione.visualizzaSottomissione(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Mostra il proprio team con l'elenco dei membri.
     *
     * @principale UC Visualizza team.
     * @param idUtente id dell'utente autenticato
     * @return il team con i suoi membri
     * @throws OperazioneNonConsentitaException se l'utente non è in un team
     */
    public TeamDettaglioRecord visualizzaMioTeam(int idUtente) {
        return logicaMioTeam.visualizzaMioTeam(ValidazioneInput.richiediId(idUtente, "id utente"));
    }
}
