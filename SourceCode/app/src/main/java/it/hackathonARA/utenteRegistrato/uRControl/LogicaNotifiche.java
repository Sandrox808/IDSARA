package it.hackathonARA.utenteRegistrato.uRControl;

import it.hackathonARA.condiviso.VerificaRuolo;
import it.hackathonARA.condiviso.eccezioni.RisorsaNonTrovataException;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lettura delle notifiche scritte dagli osservatori dell'hackathon (pattern Observer).
 * <p>
 * Vale per ogni utente registrato: membri dei team e staff.
 *
 * @bce Control
 */
@Service
public class LogicaNotifiche {

    private final VerificaRuolo verificaRuolo;
    private final NotificaDao notificaDao;

    /**
     * Crea il Control. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param verificaRuolo controlli sul ruolo dell'utente
     * @param notificaDao   accesso alla tabella {@code notifica}
     */
    public LogicaNotifiche(VerificaRuolo verificaRuolo, NotificaDao notificaDao) {
        this.verificaRuolo = verificaRuolo;
        this.notificaDao = notificaDao;
    }

    /**
     * Restituisce le notifiche dell'utente e le segna come lette. Nel risultato il campo
     * {@code letta} indica lo stato <i>prima</i> di questa lettura, così l'utente vede quali sono nuove.
     *
     * @principale UC Visualizza notifiche.
     * @param idUtente id dell'utente autenticato
     * @return le notifiche, dalla più recente
     * @throws RisorsaNonTrovataException se l'utente non esiste
     */
    @Transactional
    public List<NotificaRecord> visualizzaNotifiche(int idUtente) {
        verificaRuolo.richiediUtente(idUtente);
        List<NotificaRecord> notifiche = notificaDao.elencaPerDestinatario(idUtente);
        notificaDao.segnaComeLette(idUtente);
        return notifiche;
    }
}
