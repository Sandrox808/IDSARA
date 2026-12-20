package it.hackathonARA.mentore.mEEntity;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Accesso alla tabella {@code call_supporto}.
 *
 * @bce Entity
 */
@Repository
public class CallSupportoDao {

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC
     */
    public CallSupportoDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Salva una call proposta da un Mentore.
     *
     * @supporto Scrittura, UC Proponi call.
     * @param idRichiesta richiesta a cui la call risponde
     * @param idMentore   Mentore che propone la call
     * @param dataOra     data e ora della call
     * @param link        link restituito dal Calendar
     * @return la call salvata
     */
    public CallSupportoRecord inserisci(int idRichiesta, int idMentore, OffsetDateTime dataOra, String link) {
        return jdbc.sql("""
                        INSERT INTO call_supporto (id_richiesta, id_mentore, data_ora, link)
                        VALUES (:idRichiesta, :idMentore, :dataOra, :link)
                        RETURNING id, id_richiesta, id_mentore, data_ora, link, data_creazione
                        """)
                .param("idRichiesta", idRichiesta)
                .param("idMentore", idMentore)
                .param("dataOra", dataOra)
                .param("link", link)
                .query(CallSupportoDao::mappa)
                .single();
    }

    /**
     * Elenca le call proposte a un team per un hackathon, in ordine di data.
     *
     * @supporto Lettura, UC Visualizza call di supporto.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @return le call del team
     */
    public List<CallSupportoRecord> elencaPerTeam(int idTeam, int idHackathon) {
        return jdbc.sql("""
                        SELECT c.id, c.id_richiesta, c.id_mentore, c.data_ora, c.link, c.data_creazione
                        FROM call_supporto c
                        JOIN richiesta_supporto r ON r.id = c.id_richiesta
                        WHERE r.id_team = :idTeam AND r.id_hackathon = :idHackathon
                        ORDER BY c.data_ora, c.id
                        """)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .query(CallSupportoDao::mappa)
                .list();
    }

    /**
     * Converte una riga in record.
     *
     * @supporto Mappatura riga → record.
     * @param rs         riga corrente
     * @param numeroRiga numero della riga
     * @return il record
     * @throws SQLException se la lettura fallisce
     */
    private static CallSupportoRecord mappa(ResultSet rs, int numeroRiga) throws SQLException {
        return new CallSupportoRecord(
                rs.getInt("id"),
                rs.getInt("id_richiesta"),
                rs.getInt("id_mentore"),
                rs.getObject("data_ora", OffsetDateTime.class),
                rs.getString("link"),
                rs.getObject("data_creazione", OffsetDateTime.class));
    }
}
