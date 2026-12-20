package it.hackathonARA.mentore.mEBoundary;

import java.time.OffsetDateTime;

/**
 * Interfaccia verso il <b>Calendar</b>, servizio esterno con cui i Mentori prenotano
 * le call di supporto con i team.
 * <p>
 * È una Boundary perché rappresenta un attore esterno: il resto del sistema dipende
 * solo da questa interfaccia. Oggi l'implementazione è {@link CalendarSimulato}; un
 * servizio reale si collegherà scrivendo un adattatore che implementa questa interfaccia.
 *
 * @bce Boundary
 */
public interface SistemaCalendar {

    /**
     * Prenota una call sul calendario esterno.
     *
     * @principale Sistema esterno, UC Proponi call.
     * @param titolo      titolo dell'evento
     * @param descrizione descrizione dell'evento, per esempio il testo della richiesta
     * @param dataOra     data e ora di inizio della call
     * @return il link per partecipare alla call
     */
    String pianificaCall(String titolo, String descrizione, OffsetDateTime dataOra);
}
