package it.hackathonARA.hackathon.hEntity;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Data Access Object per la tabella {@code moderatore}, che assegna i Mentori agli hackathon.
 * <p>
 * Il Giudice non sta in questa tabella: ha la colonna dedicata {@code hackathon.giudice}.
 * L'indice unico {@code moderatore_utente_unico} garantisce che un Mentore affianchi
 * un solo hackathon.
 *
 * @bce Entity
 */
@Repository
public class ModeratoreDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public ModeratoreDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Assegna un Mentore a un hackathon.
     *
     * @principale Entity, UC Crea hackathon, Aggiungi mentore.
     * @param idMentore   id dell'utente Mentore
     * @param idHackathon id dell'hackathon
     * @throws org.springframework.dao.DuplicateKeyException se il Mentore è già assegnato a un hackathon
     */
    public void inserisci(int idMentore, int idHackathon) {
        jdbc.sql("INSERT INTO moderatore (id_utente, id_hackathon) VALUES (:idUtente, :idHackathon)")
                .param("idUtente", idMentore)
                .param("idHackathon", idHackathon)
                .update();
    }

    /**
     * Verifica se un utente è Mentore di un hackathon.
     *
     * @principale Entity, usato dai controlli sullo staff dell'hackathon.
     * @param idUtente    id dell'utente
     * @param idHackathon id dell'hackathon
     * @return {@code true} se l'utente è Mentore di quell'hackathon
     */
    public boolean esiste(int idUtente, int idHackathon) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM moderatore WHERE id_utente = :idUtente AND id_hackathon = :idHackathon)")
                .param("idUtente", idUtente)
                .param("idHackathon", idHackathon)
                .query(Boolean.class)
                .single();
    }
}
