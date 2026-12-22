package it.hackathonARA.utenteRegistrato.uRBoundary;

import it.hackathonARA.condiviso.ValidazioneInput;
import it.hackathonARA.hackathon.hEntity.HackathonDettaglioRecord;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.team.tEntity.TeamRecord;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaHackathonUtente;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaInviti;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaNotifiche;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaProfilo;
import it.hackathonARA.utenteRegistrato.uRControl.LogicaTeam;
import it.hackathonARA.utenteRegistrato.uREntity.InvitoRecord;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaRecord;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Punto di ingresso delle operazioni dell'Utente Registrato.
 * <p>
 * Ogni metodo riceve {@code idUtente}, l'id dell'utente autenticato, letto dal token JWT da
 * {@link UtenteRegistratoController}, così che un utente non
 * possa agire al posto di un altro. Le operazioni pubbliche (elenco hackathon) si
 * trovano in {@link it.hackathonARA.utenteVisitatore.uVBoundary.UtenteVisitatoreBoundary}.
 *
 * @bce Boundary
 */
@Component
public class UtenteRegistratoBoundary {

    private final LogicaTeam logicaTeam;
    private final LogicaInviti logicaInviti;
    private final LogicaHackathonUtente logicaHackathon;
    private final LogicaNotifiche logicaNotifiche;
    private final LogicaProfilo logicaProfilo;

    /**
     * Crea la Boundary. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param logicaTeam      logica di creazione dei team
     * @param logicaInviti    logica degli inviti
     * @param logicaHackathon logica di consultazione completa degli hackathon
     * @param logicaNotifiche logica di lettura delle notifiche
     * @param logicaProfilo   logica di lettura del profilo
     */
    public UtenteRegistratoBoundary(LogicaTeam logicaTeam, LogicaInviti logicaInviti,
                                    LogicaHackathonUtente logicaHackathon, LogicaNotifiche logicaNotifiche,
                                    LogicaProfilo logicaProfilo) {
        this.logicaTeam = logicaTeam;
        this.logicaInviti = logicaInviti;
        this.logicaHackathon = logicaHackathon;
        this.logicaNotifiche = logicaNotifiche;
        this.logicaProfilo = logicaProfilo;
    }

    /**
     * Crea un nuovo team con l'utente come primo membro.
     *
     * @principale UC Crea team.
     * @param idUtente id dell'utente autenticato
     * @param nomeTeam nome del team, massimo 100 caratteri
     * @return il team creato
     * @throws DatiNonValidiException           se il nome è vuoto o troppo lungo
     * @throws OperazioneNonConsentitaException se l'utente fa già parte di un team o il nome è già usato
     */
    public TeamRecord creaTeam(int idUtente, String nomeTeam) {
        return logicaTeam.creaTeam(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediTesto(nomeTeam, "nome del team", ValidazioneInput.LUNGHEZZA_NOME));
    }

    /**
     * Invita un utente a unirsi al proprio team.
     *
     * @principale UC Invita utente.
     * @param idUtente         id dell'utente autenticato, che deve essere membro di un team
     * @param mailDestinatario mail dell'utente da invitare
     * @return l'id dell'invito creato
     * @throws DatiNonValidiException           se la mail non ha un formato valido
     * @throws RisorsaNonTrovataException       se nessun utente ha quella mail
     * @throws OperazioneNonConsentitaException se l'invito non è consentito (vedi {@link LogicaInviti})
     */
    public int invitaUtente(int idUtente, String mailDestinatario) {
        return logicaInviti.invitaUtente(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediMail(mailDestinatario));
    }

    /**
     * Elenca gli inviti in attesa ricevuti dall'utente.
     *
     * @principale UC Visualizza inviti.
     * @param idUtente id dell'utente autenticato
     * @return gli inviti in attesa, dal più recente
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    public List<InvitoRecord> visualizzaInvitiRicevuti(int idUtente) {
        return logicaInviti.visualizzaInvitiRicevuti(ValidazioneInput.richiediId(idUtente, "id utente"));
    }

    /**
     * Accetta un invito ed entra nel team.
     *
     * @principale UC Accetta invito.
     * @param idUtente id dell'utente autenticato
     * @param idInvito id dell'invito
     * @return il team in cui l'utente è entrato
     * @throws RisorsaNonTrovataException       se l'invito non esiste o non è dell'utente
     * @throws OperazioneNonConsentitaException se l'invito non è più valido o il team è al completo
     */
    public TeamRecord accettaInvito(int idUtente, int idInvito) {
        return logicaInviti.accettaInvito(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idInvito, "id invito"));
    }

    /**
     * Rifiuta un invito.
     *
     * @principale UC Rifiuta invito.
     * @param idUtente id dell'utente autenticato
     * @param idInvito id dell'invito
     * @throws RisorsaNonTrovataException       se l'invito non esiste o non è dell'utente
     * @throws OperazioneNonConsentitaException se l'invito non è più in attesa
     */
    public void rifiutaInvito(int idUtente, int idInvito) {
        logicaInviti.rifiutaInvito(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idInvito, "id invito"));
    }

    /**
     * Mostra tutte le informazioni di un hackathon: regolamento, staff e vincitore compresi.
     *
     * @principale UC Consulta dettaglio hackathon.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return il dettaglio completo dell'hackathon
     * @throws RisorsaNonTrovataException se l'utente o l'hackathon non esistono
     */
    public HackathonDettaglioRecord visualizzaDettaglioHackathon(int idUtente, int idHackathon) {
        return logicaHackathon.visualizzaDettaglioHackathon(
                ValidazioneInput.richiediId(idUtente, "id utente"),
                ValidazioneInput.richiediId(idHackathon, "id hackathon"));
    }

    /**
     * Mostra le notifiche dell'utente (cambi di stato degli hackathon, vincitore, premio)
     * e le segna come lette.
     *
     * @principale UC Visualizza notifiche.
     * @param idUtente id dell'utente autenticato
     * @return le notifiche, dalla più recente
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    public List<NotificaRecord> visualizzaNotifiche(int idUtente) {
        return logicaNotifiche.visualizzaNotifiche(ValidazioneInput.richiediId(idUtente, "id utente"));
    }

    /**
     * Mostra i dati dell'utente autenticato, compreso il ruolo attuale.
     *
     * @principale UC Visualizza profilo.
     * @param idUtente id dell'utente autenticato
     * @return id, ruolo, nome pubblico e mail
     * @throws DatiNonValidiException     se l'id non è valido
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    public UtenteInfoPubblicheRecord visualizzaProfilo(int idUtente) {
        return logicaProfilo.visualizzaProfilo(ValidazioneInput.richiediId(idUtente, "id utente"));
    }
}
