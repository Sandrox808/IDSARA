package it.hackathonARA.team.tEntity;

import it.hackathonARA.condiviso.ClasseUtente;
import it.hackathonARA.utenteRegistrato.uREntity.UtenteInfoPubblicheRecord;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object per le tabelle {@code team} e {@code membri_team}.
 * <p>
 * La chiave primaria di {@code membri_team} è {@code id_utente}: è il database stesso
 * a garantire che un utente appartenga al massimo a un team.
 *
 * @bce Entity
 */
@Repository
public class TeamDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public TeamDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserisce un nuovo team e restituisce l'id generato dal database.
     *
     * @principale Entity, UC Crea team.
     * @param nome nome del team
     * @return l'id del nuovo team
     * @throws org.springframework.dao.DuplicateKeyException se il nome è già usato
     *                                                       (indice {@code team_nome_unico})
     */
    public int inserisci(String nome) {
        return jdbc.sql("INSERT INTO team (nome_del_team) VALUES (:nome) RETURNING id")
                .param("nome", nome)
                .query(Integer.class)
                .single();
    }

    /**
     * Verifica se esiste già un team con lo stesso nome, senza distinguere maiuscole e minuscole.
     *
     * @principale Entity, UC Crea team.
     * @param nome nome da cercare
     * @return {@code true} se il nome è già usato
     */
    public boolean esisteNome(String nome) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM team WHERE lower(nome_del_team) = lower(:nome))")
                .param("nome", nome)
                .query(Boolean.class)
                .single();
    }

    /**
     * Aggiunge un utente ai membri di un team.
     *
     * @principale Entity, UC Crea team, Accetta invito.
     * @param idTeam   id del team
     * @param idUtente id dell'utente da aggiungere
     * @throws org.springframework.dao.DuplicateKeyException se l'utente è già membro di un team
     */
    public void aggiungiMembro(int idTeam, int idUtente) {
        jdbc.sql("INSERT INTO membri_team (id_utente, id_team) VALUES (:idUtente, :idTeam)")
                .param("idUtente", idUtente)
                .param("idTeam", idTeam)
                .update();
    }

    /**
     * Cerca il team a cui appartiene un utente.
     *
     * @principale Entity, usato da tutti i casi d'uso del Membro del Team.
     * @param idUtente id dell'utente
     * @return l'id del team, oppure vuoto se l'utente non appartiene a nessun team
     */
    public Optional<Integer> trovaIdTeamDiUtente(int idUtente) {
        return jdbc.sql("SELECT id_team FROM membri_team WHERE id_utente = :idUtente")
                .param("idUtente", idUtente)
                .query(Integer.class)
                .optional();
    }

    /**
     * Cerca un team per id.
     *
     * @principale Entity, UC Visualizza team.
     * @param idTeam id del team
     * @return il team trovato, oppure vuoto se non esiste
     */
    public Optional<TeamRecord> trovaPerId(int idTeam) {
        return jdbc.sql("SELECT id, nome_del_team FROM team WHERE id = :id")
                .param("id", idTeam)
                .query((rs, numeroRiga) -> new TeamRecord(rs.getInt("id"), rs.getString("nome_del_team")))
                .optional();
    }

    /**
     * Elenca i membri di un team.
     *
     * @principale Entity, UC Visualizza team.
     * @param idTeam id del team
     * @return le informazioni pubbliche dei membri, in ordine alfabetico di nome pubblico
     */
    public List<UtenteInfoPubblicheRecord> elencaMembri(int idTeam) {
        return jdbc.sql("""
                        SELECT u.id, u.class, u.nome_pubblico, u.mail
                        FROM membri_team mt
                        JOIN utente u ON u.id = mt.id_utente
                        WHERE mt.id_team = :idTeam
                        ORDER BY u.nome_pubblico
                        """)
                .param("idTeam", idTeam)
                .query((rs, numeroRiga) -> new UtenteInfoPubblicheRecord(
                        rs.getInt("id"),
                        ClasseUtente.daCodice(rs.getInt("class")),
                        rs.getString("nome_pubblico"),
                        rs.getString("mail")))
                .list();
    }

    /**
     * Conta i membri di un team.
     *
     * @principale Entity, UC Iscrivi team, Invita utente, Accetta invito.
     * @param idTeam id del team
     * @return il numero di membri
     */
    public int contaMembri(int idTeam) {
        return jdbc.sql("SELECT COUNT(*) FROM membri_team WHERE id_team = :idTeam")
                .param("idTeam", idTeam)
                .query(Integer.class)
                .single();
    }
}
