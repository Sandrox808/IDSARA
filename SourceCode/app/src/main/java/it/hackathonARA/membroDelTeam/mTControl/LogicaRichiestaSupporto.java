package it.hackathonARA.membroDelTeam.mTControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.mentore.mEEntity.CallSupportoDao;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoDao;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.team.tEntity.IscrizioneDao;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Richieste di supporto del Membro del Team ai Mentori dell'hackathon e consultazione
 * delle call proposte in risposta.
 *
 * @bce Control
 */
@Service
public class LogicaRichiestaSupporto {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final IscrizioneDao iscrizioneDao;
    private final RichiestaSupportoDao richiestaDao;
    private final CallSupportoDao callDao;
    private final NotificaDao notificaDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param iscrizioneDao accesso alla tabella {@code iscrizione}
     * @param richiestaDao  accesso alla tabella {@code richiesta_supporto}
     * @param callDao       accesso alla tabella {@code call_supporto}
     * @param notificaDao   accesso alla tabella {@code notifica}
     */
    public LogicaRichiestaSupporto(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                                   IscrizioneDao iscrizioneDao, RichiestaSupportoDao richiestaDao,
                                   CallSupportoDao callDao, NotificaDao notificaDao) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.iscrizioneDao = iscrizioneDao;
        this.richiestaDao = richiestaDao;
        this.callDao = callDao;
        this.notificaDao = notificaDao;
    }

    /**
     * Invia una richiesta di supporto ai Mentori di un hackathon a cui il team è iscritto.
     * I Mentori ricevono una notifica.
     *
     * @principale UC Invia richiesta di supporto.
     * @param idUtente    id dell'utente autenticato, membro del team
     * @param idHackathon id dell'hackathon
     * @param descrizione testo della richiesta, già controllato dalla Boundary
     * @return l'id della richiesta
     * @throws RisorsaNonTrovataException       se l'hackathon non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è in un team iscritto
     *                                          o l'hackathon non è in corso
     */
    @Transactional
    public int inviaRichiesta(int idUtente, int idHackathon, String descrizione) {
        int idTeam = richiediTeamIscritto(idUtente, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaSupporto();

        int idRichiesta = richiestaDao.inserisci(idTeam, idHackathon, idUtente, descrizione);
        notificaDao.notificaMentori(idHackathon,
                "Nuova richiesta di supporto nell'hackathon \"" + hackathon.nome() + "\": " + descrizione);
        return idRichiesta;
    }

    /**
     * Elenca le richieste di supporto inviate dal proprio team per un hackathon.
     *
     * @principale UC Visualizza richieste di supporto del team.
     * @param idUtente    id dell'utente autenticato, membro del team
     * @param idHackathon id dell'hackathon
     * @return le richieste, dalla più recente
     * @throws OperazioneNonConsentitaException se l'utente non è in un team iscritto
     */
    public List<RichiestaSupportoRecord> visualizzaRichieste(int idUtente, int idHackathon) {
        return richiestaDao.elencaPerTeam(richiediTeamIscritto(idUtente, idHackathon), idHackathon);
    }

    /**
     * Elenca le call proposte dai Mentori al proprio team per un hackathon.
     *
     * @principale UC Visualizza call di supporto.
     * @param idUtente    id dell'utente autenticato, membro del team
     * @param idHackathon id dell'hackathon
     * @return le call, in ordine di data
     * @throws OperazioneNonConsentitaException se l'utente non è in un team iscritto
     */
    public List<CallSupportoRecord> visualizzaCall(int idUtente, int idHackathon) {
        return callDao.elencaPerTeam(richiediTeamIscritto(idUtente, idHackathon), idHackathon);
    }

    /**
     * Restituisce il team dell'utente, verificando che sia iscritto all'hackathon.
     *
     * @supporto Controllo di appartenenza.
     * @param idUtente    id dell'utente autenticato
     * @param idHackathon id dell'hackathon
     * @return l'id del team
     * @throws OperazioneNonConsentitaException se l'utente non è in un team o il team non è iscritto
     */
    private int richiediTeamIscritto(int idUtente, int idHackathon) {
        int idTeam = verificaRuolo.richiediTeamDelMembro(idUtente);
        if (!iscrizioneDao.esiste(idTeam, idHackathon)) {
            throw new OperazioneNonConsentitaException("Il tuo team non è iscritto a questo hackathon.");
        }
        return idTeam;
    }
}
