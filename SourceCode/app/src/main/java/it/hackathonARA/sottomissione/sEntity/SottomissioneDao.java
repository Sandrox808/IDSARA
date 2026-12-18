package it.hackathonARA.sottomissione.sEntity;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object per la tabella {@code sottomissione}.
 * <p>
 * Usa le colonne {@code contenuto} e {@code data_ultima_modifica} aggiunte da
 * {@code db/iterazione1.sql} e {@code giudizio} aggiunta da {@code db/iterazione2.sql}.
 * Il vincolo {@code sottomissione_valutazione_completa} impone che voto e giudizio
 * siano presenti insieme o assenti insieme.
 *
 * @bce Entity
 */
@Repository
public class SottomissioneDao {

    /** Colonne lette per costruire un {@link SottomissioneRecord}. */
    private static final String COLONNE = "id_team, id_hackathon, contenuto, voto, giudizio, data_ultima_modifica";

    /** Trasforma una riga della tabella in un {@link SottomissioneRecord}. */
    private static final RowMapper<SottomissioneRecord> MAPPER = (rs, numeroRiga) -> new SottomissioneRecord(
            rs.getInt("id_team"),
            rs.getInt("id_hackathon"),
            rs.getString("contenuto"),
            rs.getObject("voto", Integer.class),
            rs.getString("giudizio"),
            rs.getObject("data_ultima_modifica", OffsetDateTime.class));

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
     * @principale Entity, UC Invia sottomissione, Visualizza sottomissione, Proclama vincitore.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @return la sottomissione, oppure vuoto se il team non ha ancora consegnato
     */
    public Optional<SottomissioneRecord> trova(int idTeam, int idHackathon) {
        return jdbc.sql("SELECT " + COLONNE + " FROM sottomissione WHERE id_team = :idTeam AND id_hackathon = :idHackathon")
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .query(MAPPER)
                .optional();
    }

    /**
     * Elenca tutte le sottomissioni di un hackathon, in ordine di team.
     *
     * @principale Entity, UC Visualizza sottomissioni (staff).
     * @param idHackathon id dell'hackathon
     * @return le sottomissioni, lista vuota se nessun team ha consegnato
     */
    public List<SottomissioneRecord> elencaPerHackathon(int idHackathon) {
        return jdbc.sql("SELECT " + COLONNE + " FROM sottomissione WHERE id_hackathon = :idHackathon ORDER BY id_team")
                .param("idHackathon", idHackathon)
                .query(MAPPER)
                .list();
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
     * @param idTeam       id del team
     * @param idHackathon  id dell'hackathon
     * @param contenuto    nuovo contenuto della consegna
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

    /**
     * Registra la valutazione del Giudice: voto e giudizio insieme. Una nuova valutazione
     * sostituisce la precedente.
     *
     * @principale Entity, UC Valuta sottomissione.
     * @param idTeam      id del team
     * @param idHackathon id dell'hackathon
     * @param voto        punteggio da 0 a 10
     * @param giudizio    breve giudizio scritto
     * @return il numero di righe modificate: 0 se il team non ha consegnato, altrimenti 1
     */
    public int valuta(int idTeam, int idHackathon, int voto, String giudizio) {
        return jdbc.sql("""
                        UPDATE sottomissione
                        SET voto = :voto, giudizio = :giudizio
                        WHERE id_team = :idTeam AND id_hackathon = :idHackathon
                        """)
                .param("voto", voto)
                .param("giudizio", giudizio)
                .param("idTeam", idTeam)
                .param("idHackathon", idHackathon)
                .update();
    }

    /**
     * Conta le sottomissioni di un hackathon e quante di queste non sono ancora valutate.
     *
     * @principale Entity, UC Proclama vincitore.
     * @param idHackathon id dell'hackathon
     * @return il numero totale di sottomissioni e il numero di quelle senza voto
     */
    public ConteggioValutazioni contaValutazioni(int idHackathon) {
        return jdbc.sql("""
                        SELECT COUNT(*) AS totali, COUNT(*) FILTER (WHERE voto IS NULL) AS da_valutare
                        FROM sottomissione
                        WHERE id_hackathon = :idHackathon
                        """)
                .param("idHackathon", idHackathon)
                .query((rs, numeroRiga) -> new ConteggioValutazioni(rs.getInt("totali"), rs.getInt("da_valutare")))
                .single();
    }

    /**
     * Numero di sottomissioni di un hackathon e di quelle ancora da valutare.
     *
     * @param totali     sottomissioni consegnate
     * @param daValutare sottomissioni senza voto
     * @bce Entity
     */
    public record ConteggioValutazioni(int totali, int daValutare) {
    }
}
