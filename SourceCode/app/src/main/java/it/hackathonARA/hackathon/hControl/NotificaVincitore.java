package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Component;

/**
 * Comunica la vittoria ai membri del team vincitore: è un <b>ConcreteObserver</b>
 * del pattern Observer. Ignora gli eventi che non sono una proclamazione.
 *
 * @bce Control
 */
@Component
public class NotificaVincitore implements OsservatoreHackathon {

    private final NotificaDao notificaDao;

    /**
     * Crea l'osservatore. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param notificaDao accesso alla tabella {@code notifica}
     */
    public NotificaVincitore(NotificaDao notificaDao) {
        this.notificaDao = notificaDao;
    }

    /**
     * Scrive ai membri del team vincitore un messaggio di congratulazioni con il premio.
     *
     * @principale Pattern Observer: update, UC Proclama vincitore.
     * @param evento aggiornamento avvenuto
     */
    @Override
    public void aggiorna(EventoHackathon evento) {
        if (evento.tipo() != EventoHackathon.Tipo.VINCITORE_PROCLAMATO) {
            return;
        }
        notificaDao.notificaMembriTeam(evento.idTeamVincitore(), evento.idHackathon(),
                "Complimenti! Il tuo team ha vinto l'hackathon \"" + evento.nomeHackathon()
                        + "\" e riceverà un premio di " + evento.premio().toPlainString() + " euro.");
    }
}
