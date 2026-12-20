package it.hackathonARA.mentore.mEEntity;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Accesso alla tabella {@code segnalazione}. Le letture includono il nome del team
 * e il nome pubblico del Mentore.
 *
 * @bce Entity
 */
@Repository
public class SegnalazioneDao {

    private static final String SELEZIONE = """
            SELECT s.id, s.id_mentore, u.nome_pubblico AS nome_mentore, s.id_team, t.nome_del_team AS nome_team,
                   s.id_hackathon, s.descrizione, s.stato, s.data_creazione
            FROM segnalazione s
            JOIN team t ON t.id = s.id_team
            JOIN utente u ON u.id = s.id_mentore
            """;

    private static final RowMapper<SegnalazioneRecord> MAPPER = (rs, numeroRiga) -> new SegnalazioneRecord(
            rs.getInt("id"),
            rs.getInt("id_mentore"),
            rs.getString("nome_mentore"),
            rs.getInt("id_team"),
            rs.getString("nome_team"),
            rs.getInt("id_hackathon"),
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
    public SegnalazioneDao(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Salva una nuova segnalazione, nello stato aperta.
     *
     * @supporto Scrittura, UC Segnala team.
     * @param idMentore   Mentore che segnala
     * @param idTeam      team segnalato
     * @param idHackathon hackathon a cui il team è iscritto
     * @param descrizione motivo della segnalazione
     * @return l'id generato
     */
    public int inserisci(int idMentore, int idTeam, int idHackathon, String descrizione) {
        return jdbc.sql("""
                        INSERT INTO segnalazione (id_mentore, id_team, id_hackathon, descrizione)
                        VALUES (:idMentore, :idTeam, :idHackathon, :descrizione)
                        RETURNING id
                        """)
                .param("idMentore", idMentore)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .param("descrizione", descrizione)
                .query(Integer.class)
                .single();
    }

    /**
     * Cerca una segnalazione per id.
     *
     * @supporto Lettura.
     * @param idSegnalazione id della segnalazione
     * @return la segnalazione, se esiste
     */
    public Optional<SegnalazioneRecord> trova(int idSegnalazione) {
        return jdbc.sql(SELEZIONE + "WHERE s.id = :id")
                .param("id", idSegnalazione)
                .query(MAPPER)
                .optional();
    }

    /**
     * Elenca le segnalazioni di un hackathon: prima le aperte, poi dalla più vecchia.
     *
     * @supporto Lettura, UC Visualizza segnalazioni.
     * @param idHackathon id dell'hackathon
     * @return le segnalazioni dell'hackathon
     */
    public List<SegnalazioneRecord> elencaPerHackathon(int idHackathon) {
        return jdbc.sql(SELEZIONE + "WHERE s.id_hackathon = :idHackathon ORDER BY s.stato, s.data_creazione, s.id")
                .param("idHackathon", idHackathon)
                .query(MAPPER)
                .list();
    }

    /**
     * Segna come gestita una segnalazione ancora aperta.
     *
     * @supporto Scrittura, UC Gestisci segnalazione.
     * @param idSegnalazione id della segnalazione
     * @return {@code true} se la segnalazione era aperta ed è stata aggiornata
     */
    public boolean segnaGestita(int idSegnalazione) {
        return jdbc.sql("UPDATE segnalazione SET stato = 'GESTITA' WHERE id = :id AND stato = 'APERTA'")
                .param("id", idSegnalazione)
                .update() == 1;
    }
}
