package it.hackathonARA.mentore.mEEntity;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Accesso alla tabella {@code richiesta_supporto}. Le letture includono il nome del team.
 *
 * @bce Entity
 */
@Repository
public class RichiestaSupportoDao {

    private static final String SELEZIONE = """
            SELECT r.id, r.id_team, t.nome_del_team AS nome_team, r.id_hackathon, r.id_richiedente,
                   r.descrizione, r.stato, r.data_creazione
            FROM richiesta_supporto r
            JOIN team t ON t.id = r.id_team
            """;

    private static final RowMapper<RichiestaSupportoRecord> MAPPER = (rs, numeroRiga) -> new RichiestaSupportoRecord(
            rs.getInt("id"),
            rs.getInt("id_team"),
            rs.getString("nome_team"),
            rs.getInt("id_hackathon"),
            rs.getInt("id_richiedente"),
            rs.getString("descrizione"),
            StatoGestione.valueOf(rs.getString("stato")),
            rs.getObject("data_creazione", OffsetDateTime.class));

    private final JdbcClient jdbc;

    /**
     * Crea il DAO. Il {@link JdbcClient} è fornito da Spring.
     *
     * @supporto Costruttore.
     * @param jdbc client JDBC
     */
    public RichiestaSupportoDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Salva una nuova richiesta di supporto, nello stato aperta.
     *
     * @supporto Scrittura, UC Invia richiesta di supporto.
     * @param idTeam        team che chiede supporto
     * @param idHackathon   hackathon a cui il team è iscritto
     * @param idRichiedente membro del team che invia la richiesta
     * @param descrizione   testo della richiesta
     * @return l'id generato
     */
    public int inserisci(int idTeam, int idHackathon, int idRichiedente, String descrizione) {
        return jdbc.sql("""
                        INSERT INTO richiesta_supporto (id_team, id_hackathon, id_richiedente, descrizione)
                        VALUES (:idTeam, :idHackathon, :idRichiedente, :descrizione)
                        RETURNING id
                        """)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .param("idRichiedente", idRichiedente)
                .param("descrizione", descrizione)
                .query(Integer.class)
                .single();
    }

    /**
     * Cerca una richiesta per id.
     *
     * @supporto Lettura.
     * @param idRichiesta id della richiesta
     * @return la richiesta, se esiste
     */
    public Optional<RichiestaSupportoRecord> trova(int idRichiesta) {
        return jdbc.sql(SELEZIONE + "WHERE r.id = :id")
                .param("id", idRichiesta)
                .query(MAPPER)
                .optional();
    }

    /**
     * Elenca le richieste di un hackathon: prima le aperte, poi dalla più vecchia.
     *
     * @supporto Lettura, UC Visualizza richieste di supporto.
     * @param idHackathon id dell'hackathon
     * @return le richieste dell'hackathon
     */
    public List<RichiestaSupportoRecord> elencaPerHackathon(int idHackathon) {
        return jdbc.sql(SELEZIONE + "WHERE r.id_hackathon = :idHackathon ORDER BY r.stato, r.data_creazione, r.id")
                .param("idHackathon", idHackathon)
                .query(MAPPER)
                .list();
    }

    /**
     * Elenca le richieste di un team per un hackathon, dalla più recente.
     *
     * @supporto Lettura, UC Visualizza richieste di supporto del team.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @return le richieste del team
     */
    public List<RichiestaSupportoRecord> elencaPerTeam(int idTeam, int idHackathon) {
        return jdbc.sql(SELEZIONE + """
                        WHERE r.id_team = :idTeam AND r.id_hackathon = :idHackathon
                        ORDER BY r.data_creazione DESC, r.id DESC
                        """)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .query(MAPPER)
                .list();
    }

    /**
     * Segna come gestita una richiesta ancora aperta. L'aggiornamento è condizionato
     * allo stato aperta: se due Mentori rispondono insieme, solo uno ci riesce.
     *
     * @supporto Scrittura, UC Proponi call.
     * @param idRichiesta id della richiesta
     * @return {@code true} se la richiesta era aperta ed è stata aggiornata
     */
    public boolean segnaGestita(int idRichiesta) {
        return jdbc.sql("UPDATE richiesta_supporto SET stato = 'GESTITA' WHERE id = :id AND stato = 'APERTA'")
                .param("id", idRichiesta)
                .update() == 1;
    }
}
