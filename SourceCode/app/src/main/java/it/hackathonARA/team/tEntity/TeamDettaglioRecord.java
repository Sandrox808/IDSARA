package it.hackathonARA.team.tEntity;

import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;

import java.util.List;

/**
 * Team con l'elenco dei suoi membri.
 *
 * @param id     identificativo del team
 * @param nome   nome del team
 * @param membri informazioni pubbliche dei membri, in ordine alfabetico di nome pubblico
 * @bce Entity
 */
public record TeamDettaglioRecord(int id, String nome, List<UtenteInfoPubblicheRecord> membri) {
}
