package it.hackathonARA.mentore.mEEntity;

import java.time.OffsetDateTime;

/**
 * Richiesta di supporto inviata da un team ai Mentori di un hackathon.
 *
 * @bce Entity
 * @param id            identificativo della richiesta
 * @param idTeam        team che ha chiesto supporto
 * @param nomeTeam      nome del team, per mostrarlo al Mentore
 * @param idHackathon   hackathon a cui il team è iscritto
 * @param idRichiedente membro del team che ha inviato la richiesta
 * @param descrizione   testo della richiesta
 * @param stato         aperta o gestita
 * @param dataCreazione momento dell'invio
 */
public record RichiestaSupportoRecord(int id, int idTeam, String nomeTeam, int idHackathon, int idRichiedente,
                                      String descrizione, StatoGestione stato, OffsetDateTime dataCreazione) {
}
