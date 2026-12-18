package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.EventoHackathon;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hControl.NotificatoreHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao;
import it.hackathonARA.sottomissione.sEntity.SottomissioneDao.ConteggioValutazioni;
import it.hackathonARA.team.tEntity.TeamDao;
import it.hackathonARA.team.tEntity.TeamRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Proclamazione del team vincitore da parte dell'Organizzatore.
 * <p>
 * Usa i due pattern dell'hackathon: lo <b>State</b> decide se si può proclamare
 * (solo in valutazione) e porta l'hackathon a concluso; l'<b>Observer</b> comunica
 * l'esito, e i suoi osservatori avvisano i partecipanti, il team vincitore e il
 * Sistema di Pagamento. Questa classe non conosce nessuno degli osservatori.
 *
 * @bce Control
 */
@Service
public class LogicaProclamazione {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final SottomissioneDao sottomissioneDao;
    private final TeamDao teamDao;
    private final NotificatoreHackathon notificatore;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo    controlli sul ruolo dell'utente
     * @param hackathonDao     accesso alla tabella {@code hackathon}
     * @param sottomissioneDao accesso alla tabella {@code sottomissione}
     * @param teamDao          accesso alla tabella {@code team}
     * @param notificatore     soggetto del pattern Observer
     */
    public LogicaProclamazione(VerificaRuolo verificaRuolo, HackathonDao hackathonDao,
                               SottomissioneDao sottomissioneDao, TeamDao teamDao,
                               NotificatoreHackathon notificatore) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.sottomissioneDao = sottomissioneDao;
        this.teamDao = teamDao;
        this.notificatore = notificatore;
    }

    /**
     * Proclama il team vincitore e conclude l'hackathon.
     * <p>
     * Condizioni: l'hackathon è in valutazione, tutte le sottomissioni sono state
     * giudicate dal Giudice e il team ha consegnato una sottomissione. Il vincitore è
     * uno solo: dopo la proclamazione l'hackathon è concluso e non si può proclamare di nuovo.
     *
     * @principale UC Proclama vincitore.
     * @param idOrganizzatore id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon     id dell'hackathon
     * @param idTeam          id del team vincitore
     * @return il team vincitore
     * @throws RisorsaNonTrovataException       se l'hackathon o il team non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore, l'hackathon non è
     *                                          in valutazione, mancano valutazioni o il team non ha consegnato
     */
    @Transactional
    public TeamRecord proclamaVincitore(int idOrganizzatore, int idHackathon, int idTeam) {
        verificaRuolo.richiediOrganizzatoreDelHackathon(idOrganizzatore, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));
        // Pattern State: solo la fase di valutazione consente la transizione verso concluso.
        FaseHackathon.di(hackathon.stato()).concludi();

        verificaTutteValutate(idHackathon);
        TeamRecord vincitore = teamDao.trovaPerId(idTeam)
                .orElseThrow(() -> new RisorsaNonTrovataException("Team non trovato."));
        if (sottomissioneDao.trova(idTeam, idHackathon).isEmpty()) {
            throw new OperazioneNonConsentitaException(
                    "Il team \"" + vincitore.nome() + "\" non ha consegnato una sottomissione per questo hackathon.");
        }

        if (!hackathonDao.concludi(idHackathon, idTeam)) {
            throw new OperazioneNonConsentitaException(
                    "Lo stato dell'hackathon è cambiato nel frattempo: ricarica e riprova.");
        }
        notificatore.notifica(EventoHackathon.vincitoreProclamato(hackathon, vincitore.id(), vincitore.nome()));
        return vincitore;
    }

    /**
     * Verifica che il Giudice abbia valutato tutte le sottomissioni e che ce ne sia almeno una.
     *
     * @supporto Controllo della traccia: si proclama solo quando tutte le sottomissioni sono giudicate.
     * @param idHackathon id dell'hackathon
     * @throws OperazioneNonConsentitaException se non ci sono sottomissioni o alcune non sono valutate
     */
    private void verificaTutteValutate(int idHackathon) {
        ConteggioValutazioni conteggio = sottomissioneDao.contaValutazioni(idHackathon);
        if (conteggio.totali() == 0) {
            throw new OperazioneNonConsentitaException("Nessun team ha consegnato: non c'è un vincitore da proclamare.");
        }
        if (conteggio.daValutare() > 0) {
            throw new OperazioneNonConsentitaException("Il Giudice deve ancora valutare "
                    + conteggio.daValutare() + " sottomissioni su " + conteggio.totali() + ".");
        }
    }
}
