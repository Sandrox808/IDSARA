package it.hackathonARA.mentore.mEEntity;

import java.time.OffsetDateTime;

/**
 * Segnalazione di un team, inviata da un Mentore all'Organizzatore dell'hackathon.
 *
 * @bce Entity
 * @param id            identificativo della segnalazione
 * @param idMentore     Mentore che ha segnalato
 * @param nomeMentore   nome pubblico del Mentore
 * @param idTeam        team segnalato
 * @param nomeTeam      nome del team segnalato
 * @param idHackathon   hackathon a cui il team è iscritto
 * @param descrizione   motivo della segnalazione
 * @param stato         aperta o gestita
 * @param dataCreazione momento della segnalazione
 */
public record SegnalazioneRecord(int id, int idMentore, String nomeMentore, int idTeam, String nomeTeam,
                                 int idHackathon, String descrizione, StatoGestione stato,
                                 OffsetDateTime dataCreazione) {
}
