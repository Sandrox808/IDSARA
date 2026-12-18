package it.hackathonARA.hackathon.hControl;

import it.hackathonARA.hackathon.hEntity.HackathonPubblicoRecord;
import it.hackathonARA.hackathon.hEntity.StatoHackathon;

import java.math.BigDecimal;

/**
 * Aggiornamento di un hackathon comunicato agli osservatori (pattern Observer).
 * <p>
 * È il dato che il soggetto ({@link NotificatoreHackathon}) passa a ogni
 * {@link OsservatoreHackathon}: contiene tutto quello che serve per reagire,
 * così gli osservatori non devono rileggere il database.
 * Si crea con i metodi {@link #cambioStato} e {@link #vincitoreProclamato}.
 *
 * @param tipo              tipo di aggiornamento
 * @param idHackathon       id dell'hackathon
 * @param nomeHackathon     nome dell'hackathon, per i messaggi
 * @param stato             stato dell'hackathon dopo l'aggiornamento
 * @param idTeamVincitore   id del team vincitore, {@code null} se l'evento non è una proclamazione
 * @param nomeTeamVincitore nome del team vincitore, {@code null} se l'evento non è una proclamazione
 * @param premio            premio in denaro dell'hackathon, in euro
 * @bce Control
 */
public record EventoHackathon(
        Tipo tipo,
        int idHackathon,
        String nomeHackathon,
        StatoHackathon stato,
        Integer idTeamVincitore,
        String nomeTeamVincitore,
        BigDecimal premio) {

    /**
     * Tipi di aggiornamento di un hackathon.
     *
     * @bce Control
     */
    public enum Tipo {

        /** L'Organizzatore ha fatto avanzare lo stato. */
        CAMBIO_STATO,

        /** L'Organizzatore ha proclamato il vincitore: l'hackathon è concluso. */
        VINCITORE_PROCLAMATO
    }

    /**
     * Crea l'evento di cambio di stato.
     *
     * @supporto Costruzione dell'evento.
     * @param hackathon  hackathon prima del cambio
     * @param nuovoStato stato raggiunto
     * @return l'evento
     */
    public static EventoHackathon cambioStato(HackathonPubblicoRecord hackathon, StatoHackathon nuovoStato) {
        return new EventoHackathon(Tipo.CAMBIO_STATO, hackathon.id(), hackathon.nome(), nuovoStato,
                null, null, hackathon.premio());
    }

    /**
     * Crea l'evento di proclamazione del vincitore.
     *
     * @supporto Costruzione dell'evento.
     * @param hackathon hackathon concluso
     * @param idTeam    id del team vincitore
     * @param nomeTeam  nome del team vincitore
     * @return l'evento
     */
    public static EventoHackathon vincitoreProclamato(HackathonPubblicoRecord hackathon, int idTeam, String nomeTeam) {
        return new EventoHackathon(Tipo.VINCITORE_PROCLAMATO, hackathon.id(), hackathon.nome(),
                StatoHackathon.CONCLUSO, idTeam, nomeTeam, hackathon.premio());
    }
}
