package it.hackathonARA.mentore.mEControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.DatiNonValidiException;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.mentore.mEBoundary.SistemaCalendar;
import it.hackathonARA.mentore.mEEntity.CallSupportoDao;
import it.hackathonARA.mentore.mEEntity.CallSupportoRecord;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoDao;
import it.hackathonARA.mentore.mEEntity.RichiestaSupportoRecord;
import it.hackathonARA.mentore.mEEntity.StatoGestione;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Gestione delle richieste di supporto da parte del Mentore: le consulta e risponde
 * proponendo una call, prenotata tramite il Calendar esterno.
 *
 * @bce Control
 */
@Service
public class LogicaSupporto {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final RichiestaSupportoDao richiestaDao;
    private final CallSupportoDao callDao;
    private final NotificaDao notificaDao;
    private final SistemaCalendar calendar;
    private final Clock orologio;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param richiestaDao  accesso alla tabella {@code richiesta_supporto}
     * @param callDao       accesso alla tabella {@code call_supporto}
     * @param notificaDao   accesso alla tabella {@code notifica}
     * @param calendar      servizio esterno Calendar
     * @param orologio      orologio per confrontare le date con l'ora attuale
     */
    public LogicaSupporto(VerificaRuolo verificaRuolo, HackathonDao hackathonDao, RichiestaSupportoDao richiestaDao,
                          CallSupportoDao callDao, NotificaDao notificaDao, SistemaCalendar calendar, Clock orologio) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.richiestaDao = richiestaDao;
        this.callDao = callDao;
        this.notificaDao = notificaDao;
        this.calendar = calendar;
        this.orologio = orologio;
    }

    /**
     * Elenca le richieste di supporto inviate dai team dell'hackathon del Mentore.
     *
     * @principale UC Visualizza richieste di supporto.
     * @param idMentore   id dell'utente autenticato, Mentore dell'hackathon
     * @param idHackathon id dell'hackathon
     * @return le richieste, prima le aperte
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è un Mentore dell'hackathon
     */
    public List<RichiestaSupportoRecord> visualizzaRichieste(int idMentore, int idHackathon) {
        verificaRuolo.richiediMentoreDelHackathon(idMentore, idHackathon);
        return richiestaDao.elencaPerHackathon(idHackathon);
    }

    /**
     * Risponde a una richiesta di supporto proponendo una call al team.
     * <p>
     * La richiesta passa a gestita, la call viene prenotata sul Calendar e i membri
     * del team ricevono una notifica con data e link.
     *
     * @principale UC Proponi call.
     * @param idMentore   id dell'utente autenticato, Mentore dell'hackathon
     * @param idRichiesta id della richiesta di supporto
     * @param dataOra     data e ora della call: nel futuro ed entro la fine dell'hackathon
     * @return la call prenotata
     * @throws RisorsaNonTrovataException       se la richiesta non esiste
     * @throws OperazioneNonConsentitaException se l'utente non è un Mentore dell'hackathon,
     *                                          l'hackathon non è in corso o la richiesta è già gestita
     * @throws DatiNonValidiException           se la data non è valida
     */
    @Transactional
    public CallSupportoRecord proponiCall(int idMentore, int idRichiesta, OffsetDateTime dataOra) {
        RichiestaSupportoRecord richiesta = richiestaDao.trova(idRichiesta)
                .orElseThrow(() -> new RisorsaNonTrovataException("Richiesta di supporto non trovata."));
        verificaRuolo.richiediMentoreDelHackathon(idMentore, richiesta.idHackathon());
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(richiesta.idHackathon())
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        FaseHackathon.di(hackathon.stato()).verificaSupporto();
        verificaDataCall(dataOra, hackathon);

        // Aggiornamento condizionato: se un altro Mentore ha già risposto, nessuna riga cambia.
        if (richiesta.stato() == StatoGestione.GESTITA || !richiestaDao.segnaGestita(idRichiesta)) {
            throw new OperazioneNonConsentitaException("Questa richiesta di supporto è già stata gestita.");
        }
        String link = calendar.pianificaCall("Supporto HackHub: team " + richiesta.nomeTeam(),
                richiesta.descrizione(), dataOra);
        CallSupportoRecord call = callDao.inserisci(idRichiesta, idMentore, dataOra, link);
        notificaDao.notificaMembriTeam(richiesta.idTeam(), richiesta.idHackathon(),
                "Un Mentore ha proposto una call di supporto per il " + dataOra + ": " + link);
        return call;
    }

    /**
     * Controlla che la call sia fissata nel futuro ed entro la fine dell'hackathon.
     *
     * @supporto Controllo della data proposta.
     * @param dataOra   data e ora proposte
     * @param hackathon hackathon della richiesta
     * @throws DatiNonValidiException se la data non rispetta i limiti
     */
    private void verificaDataCall(OffsetDateTime dataOra, HackathonPubblicoRecord hackathon) {
        if (!dataOra.isAfter(OffsetDateTime.now(orologio))) {
            throw new DatiNonValidiException("La call deve essere fissata nel futuro.");
        }
        if (dataOra.isAfter(hackathon.dataFine())) {
            throw new DatiNonValidiException(
                    "La call deve svolgersi entro la fine dell'hackathon (" + hackathon.dataFine() + ").");
        }
    }
}
