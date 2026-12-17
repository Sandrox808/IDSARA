package it.hackathonARA.team.tEntity;

/**
 * Riga della tabella {@code team}.
 *
 * @param id   identificativo generato dal database
 * @param nome nome del team (colonna {@code nome_del_team})
 * @bce Entity
 */
public record TeamRecord(int id, String nome) {
}
