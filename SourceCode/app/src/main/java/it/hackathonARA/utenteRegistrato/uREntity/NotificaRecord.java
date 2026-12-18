package it.hackathonARA.utenteRegistrato.uREntity;

import java.time.OffsetDateTime;

/**
 * Riga della tabella {@code notifica}: un messaggio per un utente, scritto dagli
 * osservatori dell'hackathon (pattern Observer).
 *
 * @param id             id della notifica
 * @param idHackathon    hackathon a cui si riferisce, {@code null} se generica
 * @param messaggio      testo della notifica
 * @param letta          {@code true} se l'utente l'ha già vista
 * @param dataCreazione  data e ora di creazione
 * @bce Entity
 */
public record NotificaRecord(
        int id,
        Integer idHackathon,
        String messaggio,
        boolean letta,
        OffsetDateTime dataCreazione) {
}
