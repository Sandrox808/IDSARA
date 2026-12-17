package it.hackathonARA.utenteRegistrato.uREntity;

import java.time.OffsetDateTime;

/**
 * Invito a unirsi a un team, con i nomi del team e del mittente già risolti.
 *
 * @param id             identificativo dell'invito
 * @param idTeam         id del team che invita
 * @param nomeTeam       nome del team che invita
 * @param idMittente     id del membro del team che ha inviato l'invito
 * @param nomeMittente   nome pubblico del mittente
 * @param idDestinatario id dell'utente invitato
 * @param stato          stato attuale dell'invito
 * @param dataCreazione  data e ora di invio dell'invito
 * @bce Entity
 */
public record InvitoRecord(
        int id,
        int idTeam,
        String nomeTeam,
        int idMittente,
        String nomeMittente,
        int idDestinatario,
        StatoInvito stato,
        OffsetDateTime dataCreazione) {
}
