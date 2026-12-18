package it.hackathonARA.sottomissione.sEntity;

import java.time.OffsetDateTime;

/**
 * Riga della tabella {@code sottomissione}: il progetto consegnato da un team per un hackathon.
 *
 * @param idTeam             id del team che ha consegnato
 * @param idHackathon        id dell'hackathon
 * @param contenuto          contenuto della consegna, per esempio il link al repository
 * @param voto               punteggio da 0 a 10 assegnato dal Giudice, {@code null} se non ancora valutata
 * @param giudizio           breve giudizio scritto del Giudice, {@code null} se non ancora valutata
 * @param dataUltimaModifica data e ora dell'ultimo invio o aggiornamento
 * @bce Entity
 */
public record SottomissioneRecord(
        int idTeam,
        int idHackathon,
        String contenuto,
        Integer voto,
        String giudizio,
        OffsetDateTime dataUltimaModifica) {
}
