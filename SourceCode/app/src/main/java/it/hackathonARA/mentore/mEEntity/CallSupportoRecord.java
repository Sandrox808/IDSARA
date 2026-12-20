package it.hackathonARA.mentore.mEEntity;

import java.time.OffsetDateTime;

/**
 * Call di supporto proposta da un Mentore in risposta a una richiesta e prenotata sul Calendar.
 *
 * @bce Entity
 * @param id            identificativo della call
 * @param idRichiesta   richiesta di supporto a cui risponde
 * @param idMentore     Mentore che ha proposto la call
 * @param dataOra       data e ora della call
 * @param link          link alla call restituito dal Calendar
 * @param dataCreazione momento della proposta
 */
public record CallSupportoRecord(int id, int idRichiesta, int idMentore, OffsetDateTime dataOra, String link,
                                 OffsetDateTime dataCreazione) {
}
