package it.hackathonARA.mentore.mEBoundary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Implementazione simulata del {@link SistemaCalendar}: non crea eventi reali, scrive
 * la prenotazione nel log e restituisce un link inventato.
 * <p>
 * Serve finché il progetto non è collegato a un calendario reale.
 *
 * @bce Boundary
 */
@Component
public class CalendarSimulato implements SistemaCalendar {

    /** Indirizzo fittizio delle call simulate. */
    static final String BASE_LINK = "https://calendar.hackhub.invalid/call/";

    private static final Logger LOG = LoggerFactory.getLogger(CalendarSimulato.class);

    /**
     * Crea il servizio simulato.
     *
     * @supporto Costruttore.
     */
    public CalendarSimulato() {
    }

    /**
     * Simula la prenotazione della call.
     *
     * @principale Sistema esterno, UC Proponi call.
     * @param titolo      titolo dell'evento
     * @param descrizione descrizione dell'evento
     * @param dataOra     data e ora di inizio della call
     * @return un link simulato, sul dominio riservato {@code .invalid}
     */
    @Override
    public String pianificaCall(String titolo, String descrizione, OffsetDateTime dataOra) {
        String link = BASE_LINK + UUID.randomUUID();
        LOG.info("Call simulata \"{}\" il {}: {}", titolo, dataOra, link);
        return link;
    }
}
