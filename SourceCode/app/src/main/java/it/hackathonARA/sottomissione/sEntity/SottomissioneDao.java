package it.hackathonARA.sottomissione.sEntity;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;

/**
 * Data Access Object per la tabella {@code sottomissione}.
 * <p>
 * Usa le colonne {@code contenuto} e {@code data_ultima_modifica} aggiunte da
 * {@code db/iterazione1.sql}.
 *
 * @bce Entity
 */
@Repository
public class SottomissioneDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC collegato al database
     */
    public SottomissioneDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Cerca la sottomissione di un team per un hackathon.
     *
     * @principale Entity, UC Invia sottomissione, Visualizza sottomissione.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @return la sottomissione, oppure vuoto se il team non ha ancora consegnato
     */
    public Optional<SottomissioneRecord> trova(int idTeam, int idHackathon) {
        return jdbc.sql("""
                        SELECT id_team, id_hackathon, contenuto, voto, data_ultima_modifica
                        FROM sottomissione
                        WHERE id_team = :idTeam AND id_hackathon = :idHackathon
                        """)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .query((rs, numeroRiga) -> new SottomissioneRecord(
                        rs.getInt("id_team"),
                        rs.getInt("id_hackathon"),
                        rs.getString("contenuto"),
                        rs.getObject("voto", Integer.class),
                        rs.getObject("data_ultima_modifica", OffsetDateTime.class)))
                .optional();
    }

    /**
     * Inserisce la prima sottomissione di un team per un hackathon.
     *
     * @principale Entity, UC Invia sottomissione.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @param contenuto   contenuto della consegna
     * @param dataInvio   data e ora dell'invio
     * @throws org.springframework.dao.DuplicateKeyException se il team ha già una sottomissione
     */
    public void inserisci(int idTeam, int idHackathon, String contenuto, OffsetDateTime dataInvio) {
        jdbc.sql("""
                        INSERT INTO sottomissione (id_team, id_hackathon, contenuto, data_ultima_modifica)
                        VALUES (:idTeam, :idHackathon, :contenuto, :data)
                        """)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .param("contenuto", contenuto)
                .param("data", dataInvio)
                .update();
    }

    /**
     * Sostituisce il contenuto di una sottomissione esistente.
     *
     * @principale Entity, UC Aggiorna sottomissione.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @param contenuto   nuovo contenuto della consegna
     * @param dataModifica data e ora dell'aggiornamento
     * @return il numero di righe modificate: 0 se la sottomissione non esiste, altrimenti 1
     */
    public int aggiorna(int idTeam, int idHackathon, String contenuto, OffsetDateTime dataModifica) {
        return jdbc.sql("""
                        UPDATE sottomissione
                        SET contenuto = :contenuto, data_ultima_modifica = :data
                        WHERE id_team = :idTeam AND id_hackathon = :idHackathon
                        """)
                .param("contenuto", contenuto)
                .param("data", dataModifica)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .update();
    }
}
