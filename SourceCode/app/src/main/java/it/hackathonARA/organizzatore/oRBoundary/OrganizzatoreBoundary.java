package it.hackathonARA.organizzatore.oRBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.organizzatore.oRControl.DatiNuovoHackathon;
import it.hackathonARA.organizzatore.oRControl.LogicaAvanzamentoHackathon;
import it.hackathonARA.organizzatore.oRControl.LogicaCreazioneHackathon;
import it.hackathonARA.organizzatore.oRControl.LogicaProclamazione;
import it.hackathonARA.organizzatore.oRControl.LogicaSegnalazioni;
import it.hackathonARA.mentore.mEEntity.SegnalazioneRecord;
import it.hackathonARA.organizzatore.oRControl.LogicaStaffHackathon;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni dell'Organizzatore.
 * <p>
 * Ogni metodo riceve {@code idUtente}, l'id dell'utente autenticato. Oggi lo passa
 * il chiamante; con le API REST verrà letto dal token JWT.
 *
 * @bce Boundary
 */
@Component
public class OrganizzatoreBoundary {

    private final LogicaCreazioneHackathon logicaCreazione;
    private final LogicaStaffHackathon logicaStaff;
    private final LogicaAvanzamentoHackathon logicaAvanzamento;
    private final LogicaProclamazione logicaProclamazione;
    private final LogicaSegnalazioni logicaSegnalazioni;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaCreazione   logica di creazione degli hackathon
     * @param logicaStaff       logica di gestione dello staff
     * @param logicaAvanzamento   logica di avanzamento dello stato
     * @param logicaProclamazione logica di proclamazione del vincitore
     * @param logicaSegnalazioni  logica di gestione delle segnalazioni
     */
    public OrganizzatoreBoundary(LogicaCreazioneHackathon logicaCreazione, LogicaStaffHackathon logicaStaff,
                                 LogicaAvanzamentoHackathon logicaAvanzamento,
                                 LogicaProclamazione logicaProclamazione,
                                 LogicaSegnalazioni logicaSegnalazioni) {
        this.logicaCreazione = logicaCreazione;
        this.logicaStaff = logicaStaff;
        this.logicaAvanzamento = logicaAvanzamento;
        this.logicaProclamazione = logicaProclamazione;
        this.logicaSegnalazioni = logicaSegnalazioni;
    }

    /**
     * Crea un nuovo hackathon con il suo Giudice e i suoi Mentori.
     * <p>
     * Qui si controlla il formato delle mail dello staff; i controlli sugli altri campi
     * e sulla loro coerenza li esegue il Builder di
     * {@link it.hackathonARA.hackathon.hEntity.NuovoHackathon}, che li riporta tutti insieme.
     *
     * @principale UC Crea hackathon.
     * @param idUtente id dell'utente autenticato, che deve essere un Organizzatore
     * @param dati     dati del nuovo hackathon
     * @return le informazioni pubbliche dell'hackathon creato
     * @throws DatiNonValidiException           se i dati mancano o non sono validi
     * @throws RisorsaNonTrovataException       se l'utente o un membro dello staff non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è un Organizzatore o lo staff non è libero
     */
    public HackathonPubblicoRecord creaHackathon(int idUtente, DatiNuovoHackathon dati) {
        if (dati == null) {
            throw new DatiNonValidiException("I dati dell'hackathon sono obbligatori.");
        }
        List<String> mailMentori = dati.mailMentori() == null ? List.of()
                : dati.mailMentori().stream().map(ValidazioneInput::richiediMail).toList();
        DatiNuovoHackathon datiNormalizzati = new DatiNuovoHackathon(dati.nome(), dati.regolamento(),
                dati.dataFineIscrizione(), dati.dataInizio(), dati.dataFine(), dati.luogo(), dati.premio(),
                dati.dimensioneTeamMassima(), ValidazioneInput.richiediMail(dati.mailGiudice()), mailMentori);
        return logicaCreazione.creaHackathon(ValidazioneInput.richiediId(idUtente, "id utente"), datiNormalizzati);
    }

    /**
     * Aggiunge un Mentore a un hackathon già creato.
     *
     * @principale UC Aggiungi mentore.
     * @param idUtente    id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param mailMentore mail dell'utente da aggiungere come Mentore
     * @return le informazioni pubbliche del nuovo Mentore
     * @throws DatiNonValidiException           se un id o la mail non sono validi
     * @throws RisorsaNonTrovataException       se l'hackathon o l'utente non esistono
     * @throws OperazioneNonConsentitaException se l'aggiunta non è consentita
     */
    public UtenteInfoPubblicheRecord aggiungiMentore(int idUtente, int idHackathon, String mailMentore) {
        return logicaStaff.aggiungiMentore(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediMail(mailMentore));
    }

    /**
     * Fa avanzare l'hackathon allo stato successivo.
     *
     * @principale UC Avanza stato.
     * @param idUtente    id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @return il nuovo stato
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'avanzamento non è consentito ora
     */
    public StatoHackathon avanzaStato(int idUtente, int idHackathon) {
        return logicaAvanzamento.avanzaStato(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Proclama il team vincitore e conclude l'hackathon. Partecipanti, vincitore e
     * Sistema di Pagamento vengono avvisati dagli osservatori dell'hackathon.
     *
     * @principale UC Proclama vincitore.
     * @param idUtente    id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @param idTeam      id del team vincitore
     * @return il team vincitore
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'hackathon o il team non esistono
     * @throws OperazioneNonConsentitaException se la proclamazione non è consentita
     */
    public TeamRecord proclamaVincitore(int idUtente, int idHackathon, int idTeam) {
        return logicaProclamazione.proclamaVincitore(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"),
                ValidazioneInput.richiediId(idTeam, "id team"));
    }

    /**
     * Elenca le segnalazioni inviate dai Mentori per un proprio hackathon.
     *
     * @principale UC Visualizza segnalazioni.
     * @param idUtente    id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @return le segnalazioni, prima le aperte
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore dell'hackathon
     */
    public List<SegnalazioneRecord> visualizzaSegnalazioni(int idUtente, int idHackathon) {
        return logicaSegnalazioni.visualizzaSegnalazioni(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Segna una segnalazione come gestita.
     *
     * @principale UC Gestisci segnalazione.
     * @param idUtente       id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idSegnalazione id della segnalazione
     * @throws DatiNonValidiException           se un id non è valido
     * @throws RisorsaNonTrovataException       se la segnalazione non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore o la segnalazione è già gestita
     */
    public void gestisciSegnalazione(int idUtente, int idSegnalazione) {
        logicaSegnalazioni.gestisciSegnalazione(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idSegnalazione, "id segnalazione"));
    }
}
