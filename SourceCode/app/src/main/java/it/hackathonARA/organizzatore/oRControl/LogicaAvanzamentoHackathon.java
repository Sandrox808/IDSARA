package it.hackathonARA.organizzatore.oRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.OperazioneNonConsentitaException;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.hackathon.hControl.EventoHackathon;
import it.hackathonARA.hackathon.hControl.FaseHackathon;
import it.hackathonARA.hackathon.hControl.NotificatoreHackathon;
import it.hackathonARA.hackathon.hEntity.HackathonDao;
import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;

/**
 * Avanzamento dello stato di un hackathon da parte del suo Organizzatore.
 * <p>
 * È il <b>contesto</b> del pattern <b>State</b>: legge lo stato salvato, ottiene la fase
 * corrispondente con {@link FaseHackathon#di} e le delega la transizione. Le regole
 * (quando si può avanzare e verso quale stato) stanno nelle fasi, non qui.
 * <p>
 * Dopo il cambio avvisa gli osservatori (pattern <b>Observer</b>), che scrivono una
 * notifica ai membri dei team iscritti.
 *
 * @bce Control
 */
@Service
public class LogicaAvanzamentoHackathon {

    private final VerificaRuolo verificaRuolo;
    private final HackathonDao hackathonDao;
    private final Clock orologio;
    private final NotificatoreHackathon notificatore;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param hackathonDao  accesso alla tabella {@code hackathon}
     * @param orologio      orologio per confrontare le date con l'ora attuale
     * @param notificatore  soggetto del pattern Observer, avvisa i partecipanti del cambio di stato
     */
    public LogicaAvanzamentoHackathon(VerificaRuolo verificaRuolo, HackathonDao hackathonDao, Clock orologio,
                                      NotificatoreHackathon notificatore) {
        this.verificaRuolo = verificaRuolo;
        this.hackathonDao = hackathonDao;
        this.orologio = orologio;
        this.notificatore = notificatore;
    }

    /**
     * Fa avanzare l'hackathon allo stato successivo:
     * in iscrizione → in corso → in valutazione. La conclusione avviene solo con la
     * proclamazione del vincitore.
     *
     * @principale UC Avanza stato.
     * @param idOrganizzatore id dell'utente autenticato, Organizzatore dell'hackathon
     * @param idHackathon     id dell'hackathon
     * @return il nuovo stato dell'hackathon
     * @throws RisorsaNonTrovataException       se l'utente o l'hackathon non esistono
     * @throws OperazioneNonConsentitaException se l'utente non è l'Organizzatore dell'hackathon,
     *                                          la fase attuale non consente di avanzare ora,
     *                                          oppure lo stato è cambiato nel frattempo
     */
    @Transactional
    public StatoHackathon avanzaStato(int idOrganizzatore, int idHackathon) {
        verificaRuolo.richiediOrganizzatoreDelHackathon(idOrganizzatore, idHackathon);
        HackathonPubblicoRecord hackathon = hackathonDao.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato."));

        FaseHackathon attuale = FaseHackathon.di(hackathon.stato());
        FaseHackathon successiva = attuale.avanza(hackathon, OffsetDateTime.now(orologio));

        if (!hackathonDao.aggiornaStato(idHackathon, attuale.stato(), successiva.stato())) {
            throw new OperazioneNonConsentitaException(
                    "Lo stato dell'hackathon è cambiato nel frattempo: ricarica e riprova.");
        }
        notificatore.notifica(EventoHackathon.cambioStato(hackathon, successiva.stato()));
        return successiva.stato();
    }
}
