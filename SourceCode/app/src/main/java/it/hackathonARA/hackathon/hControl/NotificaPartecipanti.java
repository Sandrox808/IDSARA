package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.hackathon.hEntity.StatoHackathon;
import it.hackathonARA.utenteRegistrato.uREntity.NotificaDao;
import org.springframework.stereotype.Component;

/**
 * Avvisa tutti i membri dei team iscritti quando l'hackathon cambia stato o
 * viene proclamato il vincitore: è un <b>ConcreteObserver</b> del pattern Observer.
 *
 * @bce Control
 */
@Component
public class NotificaPartecipanti implements OsservatoreHackathon {

    private final NotificaDao notificaDao;

    /**
     * Crea l'osservatore. Le dipendenze sono fornite da Spring.
     *
     * @supporto Costruttore.
     * @param notificaDao accesso alla tabella {@code notifica}
     */
    public NotificaPartecipanti(NotificaDao notificaDao) {
        this.notificaDao = notificaDao;
    }

    /**
     * Scrive una notifica a ogni membro dei team iscritti all'hackathon.
     *
     * @principale Pattern Observer: update, UC Avanza stato, Proclama vincitore.
     * @param evento aggiornamento avvenuto
     */
    @Override
    public void aggiorna(EventoHackathon evento) {
        notificaDao.notificaMembriIscritti(evento.idHackathon(), messaggio(evento));
    }

    /**
     * Compone il testo della notifica in base al tipo di evento.
     *
     * @supporto Costruzione del messaggio.
     * @param evento aggiornamento avvenuto
     * @return il testo della notifica
     */
    static String messaggio(EventoHackathon evento) {
        return switch (evento.tipo()) {
            case CAMBIO_STATO -> "L'hackathon \"" + evento.nomeHackathon() + "\" è passato allo stato: "
                    + descrizione(evento.stato()) + ".";
            case VINCITORE_PROCLAMATO -> "L'hackathon \"" + evento.nomeHackathon()
                    + "\" è concluso: ha vinto il team \"" + evento.nomeTeamVincitore() + "\".";
        };
    }

    /**
     * Descrive uno stato con parole comprensibili all'utente.
     *
     * @supporto Costruzione del messaggio.
     * @param stato stato dell'hackathon
     * @return la descrizione dello stato
     */
    private static String descrizione(StatoHackathon stato) {
        return switch (stato) {
            case IN_ISCRIZIONE -> "in iscrizione";
            case IN_CORSO -> "in corso, le sottomissioni sono aperte";
            case IN_VALUTAZIONE -> "in valutazione, le sottomissioni sono chiuse";
            case CONCLUSO -> "concluso";
        };
    }
}
